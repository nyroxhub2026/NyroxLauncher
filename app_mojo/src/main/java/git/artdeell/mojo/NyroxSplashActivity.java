package git.artdeell.mojo;

import android.app.Activity;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Random;

/** NYROX winter welcome sequence. */
public class NyroxSplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FrameLayout root;
    private TextView message;
    private TextView subtitle;
    private ProgressBar spinner;
    private int slide = 0;
    private AudioTrack funkTrack;
    private final String[] messages = {
        "ԲԱՐԻ ԳԱԼՈՒՍՏ\nNYROX LAUNCHER",
        "Հեղինակ\nItsNyrox",
        "Շնորհակալություն Մեր Launcher\nՆերբեռնելու Համար ❤️",
        "ՄԱՂԹՈՒՄ ԵՄ ԼԱՎ ԽԱՂ ՍԻՐԵԼԻՆԵՐՍ\n\nArmenia Java Minecraft Edition 🇦🇲\n\nFPS BOOST ♾️"
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(5, 12, 27));
        getWindow().setNavigationBarColor(Color.rgb(5, 12, 27));
        startOriginalFunkLoop();
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(5, 12, 27));
        root.addView(new WinterSnowView(this), new FrameLayout.LayoutParams(-1, -1));

        TextView brand = new TextView(this);
        brand.setText("✦  NYROX  ✦");
        brand.setTextColor(Color.rgb(232, 194, 92));
        brand.setTextSize(17);
        brand.setLetterSpacing(0.18f);
        brand.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        bp.topMargin = dp(46);
        root.addView(brand, bp);

        message = new TextView(this);
        message.setTextColor(Color.WHITE);
        message.setTextSize(25);
        message.setTypeface(android.graphics.Typeface.create("sans-serif-black", 1));
        message.setGravity(Gravity.CENTER);
        message.setShadowLayer(18, 0, 0, Color.rgb(75, 178, 255));
        FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        mp.leftMargin = dp(20); mp.rightMargin = dp(20);
        root.addView(message, mp);

        subtitle = new TextView(this);
        subtitle.setText("WINTER EDITION  •  ARMENIA");
        subtitle.setTextColor(Color.rgb(142, 194, 235));
        subtitle.setTextSize(11);
        subtitle.setLetterSpacing(0.16f);
        subtitle.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        sp.bottomMargin = dp(48);
        root.addView(subtitle, sp);
        setContentView(root);
        showSlide();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }


    /** Original synthesized funk groove; generated locally, no commercial recording. */
    private void startOriginalFunkLoop() {
        try {
            final int rate = 22050;
            final double bpm = 108.0;
            final double beat = 60.0 / bpm;
            final int samples = (int)(rate * beat * 8.0);
            short[] pcm = new short[samples];
            double[] bass = {55.0, 55.0, 73.42, 82.41, 55.0, 65.41, 73.42, 49.0};
            for (int i = 0; i < samples; i++) {
                double t = i / (double) rate;
                double beatPos = t / beat;
                int step = (int) Math.floor(beatPos * 2.0) % 16;
                double within = (beatPos * 2.0) % 1.0;
                double v = 0.0;
                // Tight kick on the main pulse.
                double kickPhase = (t % beat) * 48.0;
                double kickEnv = Math.exp(-((t % beat) * 18.0));
                v += Math.sin(kickPhase) * kickEnv * 0.42;
                // Snare on beats two and four.
                double beatFrac = beatPos % 1.0;
                if (Math.abs(beatFrac - 0.5) < 0.055) {
                    double n = Math.sin(i * 12.9898) * 0.5 + Math.sin(i * 78.233) * 0.5;
                    v += n * Math.exp(-Math.abs(beatFrac - 0.5) * 42.0) * 0.16;
                }
                // Closed hi-hat on offbeats.
                if (within < 0.035) v += (Math.sin(i * 91.7) * 0.5) * (1.0 - within / 0.035) * 0.07;
                // Syncopated rounded bass line.
                if (step % 2 == 0) {
                    double env = Math.exp(-within * 5.0);
                    v += Math.sin(2.0 * Math.PI * bass[(step / 2) % bass.length] * t) * env * 0.23;
                }
                // Short bright chord stabs on selected offbeats.
                if (step == 3 || step == 7 || step == 11 || step == 15) {
                    double env = Math.exp(-within * 13.0);
                    double chord = Math.sin(2*Math.PI*220*t) + Math.sin(2*Math.PI*261.63*t) + Math.sin(2*Math.PI*329.63*t);
                    v += chord * env * 0.045;
                }
                pcm[i] = (short)(Math.max(-0.95, Math.min(0.95, v)) * 32767);
            }
            funkTrack = new AudioTrack(AudioManager.STREAM_MUSIC, rate,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                    pcm.length * 2, AudioTrack.MODE_STATIC);
            funkTrack.write(pcm, 0, pcm.length);
            funkTrack.setLoopPoints(0, pcm.length, -1);
            funkTrack.setVolume(0.55f);
            funkTrack.play();
        } catch (Exception ignored) {
            stopOriginalFunkLoop();
        }
    }

    private void stopOriginalFunkLoop() {
        if (funkTrack != null) {
            try { funkTrack.stop(); } catch (Exception ignored) { }
            try { funkTrack.release(); } catch (Exception ignored) { }
            funkTrack = null;
        }
    }

    private void showSlide() {
        if (slide >= messages.length) { showLoading(); return; }
        message.setText(messages[slide]);
        message.setTextSize(slide == 3 ? 18 : 25);
        message.setAlpha(0f);
        message.setTranslationY(dp(28));
        message.animate().alpha(1f).translationY(0f).setDuration(650)
                .setInterpolator(new DecelerateInterpolator()).withEndAction(() ->
                    handler.postDelayed(() -> {
                        message.animate().alpha(0f).translationY(-dp(24)).setDuration(450)
                                .withEndAction(() -> { slide++; showSlide(); }).start();
                    }, slide == 3 ? 1900 : 1150)
                ).start();
    }

    private void showLoading() {
        root.removeView(message);
        TextView loading = new TextView(this);
        loading.setText("ԽՆԴՐՈՒՄ ԵՄ ՍՊԱՍԵՔ...");
        loading.setTextColor(Color.WHITE);
        loading.setTextSize(20);
        loading.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        loading.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER);
        root.addView(loading, lp);
        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        pp.topMargin = dp(92);
        root.addView(progress, pp);
        loading.setAlpha(0f);
        loading.animate().alpha(1f).setDuration(500).start();
        handler.postDelayed(() -> {
            if (isFinishing()) return;
            startActivity(new android.content.Intent(this, LauncherActivity.class));
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 5000);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        stopOriginalFunkLoop();
        super.onDestroy();
    }

    private static class WinterSnowView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] x = new float[70], y = new float[70], r = new float[70], speed = new float[70];
        private final Random random = new Random(8128);
        public WinterSnowView(android.content.Context context) {
            super(context);
            for (int i=0;i<x.length;i++) { x[i]=random.nextFloat(); y[i]=random.nextFloat(); r[i]=1+random.nextFloat()*3; speed[i]=0.35f+random.nextFloat()*1.2f; }
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            int w=getWidth(), h=getHeight();
            paint.setShader(new RadialGradient(w*.5f,h*.45f,Math.max(w,h)*.8f,
                    new int[]{Color.rgb(18,48,83),Color.rgb(5,12,27)},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,paint); paint.setShader(null);
            paint.setColor(Color.WHITE); paint.setAlpha(190);
            for(int i=0;i<x.length;i++){ y[i]+=speed[i]*.0018f; x[i]+=(float)Math.sin(y[i]*9+i)*.00025f;
                if(y[i]>1.04f){y[i]=-0.03f;x[i]=random.nextFloat();}
                c.drawCircle(x[i]*w,y[i]*h,r[i],paint);
            }
            postInvalidateDelayed(32);
        }
    }
}
