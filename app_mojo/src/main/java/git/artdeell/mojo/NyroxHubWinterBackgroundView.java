package git.artdeell.mojo;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;

/** Animated winter NYROXHub background for the launcher home screen. */
public class NyroxHubWinterBackgroundView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] xs = new float[85], ys = new float[85], radii = new float[85], speeds = new float[85];
    private final Random random = new Random(2026);
    private final float density;

    public NyroxHubWinterBackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        for (int i=0;i<xs.length;i++) {
            xs[i]=random.nextFloat(); ys[i]=random.nextFloat();
            radii[i]=(1f+random.nextFloat()*2.5f)*density;
            speeds[i]=0.25f+random.nextFloat()*0.8f;
        }
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w=getWidth(), h=getHeight();
        if (w<=0 || h<=0) return;
        paint.setShader(new LinearGradient(0,0,w,h,
                new int[]{0xFF07182F,0xFF12395B,0xFF071426},null,Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,w,h,paint);
        paint.setShader(null);

        // Soft winter glow behind the seasonal greeting.
        paint.setColor(0x223E9BD0);
        canvas.drawCircle(w*0.5f,h*0.22f,w*0.48f,paint);

        paint.setTextAlign(Paint.Align.CENTER);
        paint.setShadowLayer(12*density,0,0,0xAA70CFFF);
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-black",android.graphics.Typeface.BOLD));
        paint.setTextSize(19*density);
        paint.setColor(0xFFFFE7A0);
        canvas.drawText("NYROXHUB",w*0.5f,h*0.105f,paint);
        paint.clearShadowLayer();
        paint.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));
        paint.setTextSize(14*density);
        paint.setColor(0xFFFFFFFF);
        canvas.drawText("ՇՆՈՐՀԱՎՈՐ ԱՄԱՆՈՐ",w*0.5f,h*0.145f,paint);
        canvas.drawText("ԵՒ ՍՈՒՐԲ ԾՆՈՒՆԴ 🇦🇲🎉",w*0.5f,h*0.178f,paint);

        paint.setColor(0xDDF4FBFF);
        for(int i=0;i<xs.length;i++) {
            ys[i]+=speeds[i]*0.0018f;
            xs[i]+=(float)Math.sin(ys[i]*8+i)*0.00012f;
            if(ys[i]>1.02f){ys[i]=-0.02f;xs[i]=random.nextFloat();}
            canvas.drawCircle(xs[i]*w,ys[i]*h,radii[i],paint);
        }
        postInvalidateDelayed(32);
    }
}
