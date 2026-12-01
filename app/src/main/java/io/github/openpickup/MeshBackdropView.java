package io.github.openpickup;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Backdrop for the glass surfaces.
 *
 * <p>Two styles, both rasterised once into an off-screen bitmap and then only
 * translated, so a 120 Hz panel pays one {@code drawBitmap} per frame:
 *
 * <ul>
 *   <li>{@code aurora} - a soft vertical wash with three very large, very low
 *       alpha colour fields, a top light sheen and a corner vignette;</li>
 *   <li>{@code plain} - the same wash with no colour fields, for people who
 *       prefer a quiet background.</li>
 * </ul>
 */
public final class MeshBackdropView extends View {

    private static final int GLOWS = 3;
    private static final float BLEED = 1.18f;
    private static final long DRIFT_PERIOD_MS = 30000L;
    private static final long FRAME_INTERVAL_MS = 66L;

    private final Paint meshPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint overlayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect src = new Rect();
    private final RectF dst = new RectF();

    private Bitmap mesh;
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

    private boolean aurora() {
        return !"plain".equals(Prefs.backdropStyle(getContext()));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        recycleMesh();
        if (w <= 0 || h <= 0) {
            return;
        }
        int fullW = Math.round(w * BLEED);
        int fullH = Math.round(h * BLEED);
        int bmpW = Math.max(1, fullW / 2);
        int bmpH = Math.max(1, fullH / 2);
        mesh = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(mesh);
        canvas.scale(bmpW / (float) fullW, bmpH / (float) fullH);
        rasterise(canvas, fullW, fullH);

        overlayPaint.setShader(new LinearGradient(0f, 0f, w * 0.45f, h * 0.7f,
                new int[]{0x14FFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
    }

    private void rasterise(Canvas canvas, int fullW, int fullH) {
        // 1. vertical wash: lighter at the top, slightly cooler at the bottom
        Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
        base.setShader(new LinearGradient(0f, 0f, 0f, fullH,
                new int[]{color(R.color.mesh_top), color(R.color.mesh_bottom)}, null,
                Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, fullW, fullH, base);

        if (!aurora()) {
            return;
        }

        // 2. three huge, faint colour fields instead of four loud blobs
        int[] glows = {color(R.color.glow_1), color(R.color.glow_2), color(R.color.glow_3)};
        float[][] anchors = {{0.12f, 0.06f}, {0.96f, 0.34f}, {0.62f, 1.02f}};
        float radius = Math.max(fullW, fullH) * 1.25f;
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < GLOWS; i++) {
            glow.setShader(new RadialGradient(anchors[i][0] * fullW, anchors[i][1] * fullH,
                    radius, glows[i], 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, fullW, fullH, glow);
        }

        // 3. corner vignette keeps the eyes on the content column
        Paint vignette = new Paint(Paint.ANTI_ALIAS_FLAG);
        vignette.setShader(new RadialGradient(fullW * 0.5f, fullH * 0.42f,
                Math.max(fullW, fullH) * 0.95f,
                new int[]{0x00000000, 0x1A0A1410}, new float[]{0.55f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0f, 0f, fullW, fullH, vignette);
    }

    private int color(int id) {
        return getResources().getColor(id, getContext().getTheme());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mesh == null) {
            canvas.drawColor(baseColor);
            return;
        }
        float amp = 0.03f * Math.max(getWidth(), getHeight());
        float dx = (float) Math.sin(progress * 2f * Math.PI) * amp;
        float dy = (float) Math.cos(progress * 2f * Math.PI * 0.83f) * amp;

        int marginX = Math.round((mesh.getWidth() * 2 - getWidth()) / 2f);
        int marginY = Math.round((mesh.getHeight() * 2 - getHeight()) / 2f);
        src.set(0, 0, mesh.getWidth(), mesh.getHeight());
        dst.set(-marginX + dx, -marginY + dy,
                -marginX + dx + mesh.getWidth() * 2, -marginY + dy + mesh.getHeight() * 2);
        canvas.drawBitmap(mesh, src, dst, meshPaint);
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), overlayPaint);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (isInEditMode() || drift != null) {
            return;
        }
        drift = ValueAnimator.ofFloat(0f, 1f);
        drift.setDuration(DRIFT_PERIOD_MS);
        drift.setRepeatCount(ValueAnimator.INFINITE);
        drift.setInterpolator(new LinearInterpolator());
        drift.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            private long last;

            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                long now = animation.getCurrentPlayTime();
                if (now - last < FRAME_INTERVAL_MS) {
                    return;
                }
                last = now;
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
        recycleMesh();
        super.onDetachedFromWindow();
    }

    private void recycleMesh() {
        if (mesh != null && !mesh.isRecycled()) {
            mesh.recycle();
        }
        mesh = null;
    }
}
