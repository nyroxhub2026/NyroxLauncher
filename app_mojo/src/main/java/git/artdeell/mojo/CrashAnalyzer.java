package git.artdeell.mojo;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Locale;

/**
 * NYROX V4 crash log analyzer.
 *
 * This class only diagnoses known crash signatures. It deliberately does not
 * delete worlds, edit user configuration, or claim that an issue was fixed.
 */
public final class CrashAnalyzer {
    private static final int MAX_LOG_BYTES = 1024 * 1024;

    public static final class Report {
        public final String category;
        public final String title;
        public final String details;
        public final String recommendation;
        public final boolean recognized;

        private Report(String category, String title, String details,
                       String recommendation, boolean recognized) {
            this.category = category;
            this.title = title;
            this.details = details;
            this.recommendation = recommendation;
            this.recognized = recognized;
        }

        public String toDisplayText() {
            return title + "\n\n" + details + "\n\nԻնչ փորձել՝ " + recommendation
                    + "\n\nNYROX-ը չի փոխել կամ ջնջել ձեր աշխարհներն ու ֆայլերը։";
        }
    }

    private CrashAnalyzer() { }

    public static Report analyze(File gameDirectory) {
        String log = readTail(new File(gameDirectory, "latestlog.txt"));
        File crashReport = findNewestCrashReport(new File(gameDirectory, "crash-reports"));
        if (crashReport != null) {
            log += "\n" + readTail(crashReport);
        }

        String normalized = log.toLowerCase(Locale.ROOT);

        if (normalized.contains("bufferoverflowexception")
                && (normalized.contains("glfwdisplay.readmouse")
                || normalized.contains("org.lwjgl.input.mouse"))) {
            return new Report("INPUT_BUFFER", "Հայտնաբերվել է մուտքային համակարգի սխալ",
                    "LWJGL-ի մկնիկի կամ touch input-ի բուֆերը լցվել է։ Սա հատկապես կարող է կապված լինել հին Minecraft/LWJGL տարբերակի և Android input bridge-ի համատեղելիության հետ։",
                    "Փակեք խաղը, անջատեք ավելորդ touch/mouse overlay-ները և փորձեք կրկին։ Եթե կրկնվի, ուղարկեք այս հաշվետվությունը NYROX-ին․ անհրաժեշտ կլինի ուղղել input bridge-ի համատեղելիությունը։",
                    true);
        }

        if (normalized.contains("outofmemoryerror") || normalized.contains("java heap space")) {
            return new Report("MEMORY", "Հայտնաբերվել է հիշողության պակաս",
                    "Java-ն չի կարողացել հատկացնել անհրաժեշտ հիշողությունը։",
                    "Փակեք ֆոնային հավելվածները և օգտագործեք սարքի ազատ RAM-ին համապատասխան ավելի փոքր հիշողության չափ։ Շատ մեծ RAM հատկացնելը նույնպես կարող է վատացնել վիճակը։",
                    true);
        }

        if (normalized.contains("unsupportedclassversionerror")
                || normalized.contains("class file version")
                || normalized.contains("unsupported major.minor version")) {
            return new Report("JAVA_VERSION", "Հայտնաբերվել է Java տարբերակի անհամատեղելիություն",
                    "Խաղը կամ մոդը պահանջում է Java-ի այլ տարբերակ։",
                    "Ընտրեք տվյալ Minecraft տարբերակի համար նախատեսված Java runtime-ը և նորից փորձեք։",
                    true);
        }

        if (normalized.contains("nosuchmethoderror")
                || normalized.contains("noclassdeffounderror")
                || normalized.contains("classnotfoundexception")) {
            return new Report("MOD_OR_LIBRARY", "Հայտնաբերվել է մոդի կամ գրադարանի խնդիր",
                    "Խաղը չի գտել անհրաժեշտ class կամ method։ Հնարավոր է՝ մոդերը կամ գրադարանները իրար հետ անհամատեղելի են։",
                    "Ժամանակավորապես անջատեք վերջին ավելացրած մոդը կամ վերականգնեք տվյալ տարբերակի համապատասխան մոդերի հավաքածուն։",
                    true);
        }

        if (normalized.contains("gl_out_of_memory")
                || normalized.contains("opengl error")
                || normalized.contains("failed to create framebuffer")
                || normalized.contains("could not create context")) {
            return new Report("GRAPHICS", "Հայտնաբերվել է գրաֆիկական համակարգի խնդիր",
                    "Գրաֆիկական renderer-ը չի կարողացել ստեղծել անհրաժեշտ ռեսուրսը կամ context-ը։",
                    "Փորձեք ավելի թեթև renderer/գրաֆիկական կարգավորումներ, նվազեցրեք render distance-ը և անջատեք shaders-ը։",
                    true);
        }

        if (log.trim().isEmpty()) {
            return new Report("NO_LOG", "Crash-ի մանրամասները չեն գտնվել",
                    "NYROX-ը չգտավ latestlog.txt կամ crash report-ում վերլուծելի սխալի ստորագրություն։",
                    "Կրկին գործարկեք խաղը։ Եթե այն նորից փակվի, բացեք log-երի բաժինը և ուղարկեք latestlog.txt-ը։",
                    false);
        }

        return new Report("UNKNOWN", "Հայտնաբերվել է անհայտ crash",
                "Log-ը կարդացվել է, բայց հայտնի սխալի ստորագրություն չի գտնվել։",
                "Ուղարկեք latestlog.txt-ը և crash-reports թղթապանակի վերջին հաշվետվությունը՝ ճշգրիտ պատճառը պարզելու համար։",
                false);
    }

    private static String readTail(File file) {
        if (file == null || !file.isFile() || !file.canRead()) return "";
        RandomAccessFile input = null;
        try {
            input = new RandomAccessFile(file, "r");
            long length = input.length();
            long start = Math.max(0, length - MAX_LOG_BYTES);
            input.seek(start);
            byte[] data = new byte[(int) (length - start)];
            input.readFully(data);
            return new String(data, "UTF-8");
        } catch (IOException ignored) {
            return "";
        } finally {
            if (input != null) {
                try { input.close(); } catch (IOException ignored) { }
            }
        }
    }

    private static File findNewestCrashReport(File directory) {
        File[] reports = directory == null ? null : directory.listFiles();
        if (reports == null) return null;
        File newest = null;
        for (File file : reports) {
            if (file.isFile() && (newest == null
                    || file.lastModified() > newest.lastModified())) {
                newest = file;
            }
        }
        return newest;
    }
}
