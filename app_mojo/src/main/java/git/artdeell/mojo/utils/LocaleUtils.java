package git.artdeell.mojo.utils;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import androidx.preference.PreferenceManager;

import java.util.Locale;

import git.artdeell.mojo.prefs.LauncherPreferences;

/** Applies the language selected in NYROX Launcher settings. */
public class LocaleUtils extends ContextWrapper {
    public LocaleUtils(Context base) { super(base); }

    public static ContextWrapper setLocale(Context context) {
        if (LauncherPreferences.DEFAULT_PREF == null) {
            LauncherPreferences.DEFAULT_PREF = PreferenceManager.getDefaultSharedPreferences(context);
        }

        String language = LauncherPreferences.DEFAULT_PREF.getString("launcher_language", null);
        if (language == null || language.trim().isEmpty()) {
            boolean oldEnglish = LauncherPreferences.DEFAULT_PREF.getBoolean("force_english", false);
            language = oldEnglish ? "en" : "hy";
            LauncherPreferences.DEFAULT_PREF.edit().putString("launcher_language", language).apply();
        }

        final Locale locale;
        switch (language) {
            case "en": locale = Locale.ENGLISH; break;
            case "hi-Latn": locale = Locale.forLanguageTag("hi-Latn-IN"); break;
            case "hy":
            default: locale = Locale.forLanguageTag("hy-AM"); break;
        }

        Locale.setDefault(locale);
        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());
        configuration.setLocale(locale);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList list = new LocaleList(locale);
            LocaleList.setDefault(list);
            configuration.setLocales(list);
        }
        Context localized = context.createConfigurationContext(configuration);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        return new LocaleUtils(localized);
    }
}
