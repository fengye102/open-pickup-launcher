package io.github.openpickup;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * The "liquid glass" backdrop: four soft colour blobs drifting very slowly under
 * a top light source. Glass cards above it pick up these colours through their
 * translucency, which is what sells the frosted material look.
 *
 * <p>No wallpaper access, no permissions, no bitmaps: four {@link RadialGradient}
 * shaders moved with a matrix, so a frame costs a handful of draw calls.
 */
public final class MeshBackdropView extends View {

    private static final int BLOB_COUNT = 4;
    private static final long DRIFT_PERIOD_MS = 26000L;
    private static final float DRIFT_AMPLITUDE = 0.06f;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RadialGradient[] blobs = new RadialGradient[BLOB_COUNT];
    private final Matrix matrix = new Matrix();
    private final float[] centerX = new float[BLOB_COUNT];
    private final float[] centerY = new float[BLOB_COUNT];
    private final float[] phase = {0f, 1.7f, 3.1f, 4.6f};
    private final float[] spread = {1.15f, 1.00f, 0.88f, 1.05f};

    private int baseColor;
    private float progress;
    private ValueAnimator drift;

    public MeshBackdropView(Context context) {
        this(context, null);
    }

    public MeshBackdropView(Context context, AttributeSet attrs) {
        super(context, attrs);
        baseColor = context.getResources().getColor(R.color.mesh_base, context.getTheme());
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float radius = Math.max(w, h) * 0.85f;
        int[] colors = {
                getResources().getColor(R.color.mesh_blob_1, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_2, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_3, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_4, getContext().getTheme())};
        for (int i = 0; i < BLOB_COUNT; i++) {
            // shader is built at the origin and moved with a matrix every frame
            blobs[i] = new RadialGradient(0f, 0f, radius * spread[i], colors[i], 0x00FFFFFF,
                    Shader.TileMode.CLAMP);
        }
        centerX[0] = w * 0.18f;
        centerY[0] = h * 0.12f;
        centerX[1] = w * 0.92f;
        centerY[1] = h * 0.28f;
        centerX[2] = w * 0.24f;
        centerY[2] = h * 0.80f;
        centerX[3] = w * 0.85f;
        centerY[3] = h * 0.94f;

        sheenPaint.setShader(new LinearGradient(0f, 0f, w * 0.35f, h * 0.55f,
                new int[]{0x1AFFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(baseColor);
        float amp = DRIFT_AMPLITUDE * Math.max(getWidth(), getHeight());
        for (int i = 0; i < BLOB_COUNT; i++) {
            RadialGradient shader = blobs[i];
            if (shader == null) {
                continue;
            }
            float dx = (float) Math.sin(progress * 2f * Math.PI + phase[i]) * amp;
            float dy = (float) Math.cos(progress * 2f * Math.PI * 0.83f + phase[i]) * amp;
            matrix.setTranslate(centerX[i] + dx, centerY[i] + dy);
            shader.setLocalMatrix(matrix);
            paint.setShader(shader);
            canvas.drawRect(0f, 0f, getWidth(), getHeight(), paint);
        }
        paint.setShader(null);
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), sheenPaint);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (isInEditMode()) {
            return;
        }
        drift = ValueAnimator.ofFloat(0f, 1f);
        drift.setDuration(DRIFT_PERIOD_MS);
        drift.setRepeatCount(ValueAnimator.INFINITE);
        drift.setInterpolator(new LinearInterpolator());
        drift.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                progress = (float) animation.getAnimatedValue();
                invalidate();
            }
        });
        drift.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (drift != null) {
            drift.cancel();
            drift = null;
        }
        super.onDetachedFromWindow();
    }
}
