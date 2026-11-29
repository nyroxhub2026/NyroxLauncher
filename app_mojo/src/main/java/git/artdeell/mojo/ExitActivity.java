package git.artdeell.mojo;

import static git.artdeell.mojo.Tools.shareLog;

import android.content.Context;

import java.io.File;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

@Keep
public class ExitActivity extends androidx.appcompat.app.AppCompatActivity {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        int code = -1;
        boolean isSignal = false;
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            code = extras.getInt("code", -1);
            isSignal = extras.getBoolean("isSignal", false);
        }

        CrashAnalyzer.Report report = CrashAnalyzer.analyze(new File(Tools.DIR_GAME_HOME));
        String exitReason = isSignal
                ? "Խաղը փակվել է համակարգային ազդանշանի պատճառով։"
                : "Խաղը փակվել է exit code " + code + " կոդով։";
        String message = exitReason + "\n\n" + report.toDisplayText();

        new AlertDialog.Builder(this)
                .setTitle("NYROX Smart Recovery")
                .setMessage(message)
                .setPositiveButton("Բացել NYROX Launcher", (dialog, which) -> {
                    Intent launcher = new Intent(this, LauncherActivity.class);
                    launcher.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launcher);
                })
                .setNeutralButton(R.string.main_share_logs, (dialog, which) -> shareLog(this))
                .setNegativeButton("Փակել", (dialog, which) -> finish())
                .setOnDismissListener(dialog -> finish())
                .setCancelable(true)
                .show();
    }

    /**
     * Called by the native JRE launcher when the game process exits.
     * A zero exit code is a normal game exit; non-zero exits are analyzed.
     */
    @SuppressWarnings("unused")
    public static void showExitMessage(Context ctx, int code, boolean isSignal) {
        if (!isSignal && code == 0) {
            if (ctx != null) Tools.restartLauncherActivity(ctx);
            System.exit(0);
            return;
        }

        Object lock = new Object();
        Tools.runOnUiThread(() -> {
            Intent intent = new Intent(ctx, ExitActivity.class);
            intent.putExtra("code", code);
            intent.putExtra("isSignal", isSignal);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
            synchronized (lock) {
                lock.notify();
            }
        });
        synchronized (lock) {
            try {
                lock.wait();
            } catch (InterruptedException e) {
                android.util.Log.e("ExitActivity", "Waiting on lock failed: " + e);
                Thread.currentThread().interrupt();
            }
        }
        System.exit(0);
    }
}
