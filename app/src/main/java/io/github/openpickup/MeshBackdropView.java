package io.github.openpickup;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * The "liquid glass" backdrop.
 *
 * <p>The radial gradients are rasterised <b>once</b> into an off-screen bitmap
 * at half resolution; the drift animation then only translates that bitmap.
 * Repainting a mesh by re-shading four gradients every frame is what makes
 * glass UIs feel heavy on 120 Hz panels, so we skip it: per frame this view
 * costs one {@code drawBitmap}.
 */
public final class MeshBackdropView extends View {

    private static final int BLOB_COUNT = 4;
    /** Extra area rendered around the view so translation never reveals an edge. */
    private static final float BLEED = 1.18f;
    private static final long DRIFT_PERIOD_MS = 26000L;
    private static final long FRAME_INTERVAL_MS = 66L; // ~15 fps is plenty for a slow drift

    private final Paint meshPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix transform = new Matrix();
    private final Rect src = new Rect();
    private final RectF dst = new RectF();
    private final float[] centerX = new float[BLOB_COUNT];
    private final float[] centerY = new float[BLOB_COUNT];
    private final float[] phase = {0f, 1.7f, 3.1f, 4.6f};
    private final float[] spread = {1.15f, 1.00f, 0.88f, 1.05f};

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

        sheenPaint.setShader(new LinearGradient(0f, 0f, w * 0.42f, h * 0.65f,
                new int[]{0x1AFFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
    }

    /** One-off shading pass; never runs during the drift animation. */
    private void rasterise(Canvas canvas, int fullW, int fullH) {
        canvas.drawColor(baseColor);
        float radius = Math.max(fullW, fullH) * 0.85f;
        int[] colors = {
                getResources().getColor(R.color.mesh_blob_1, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_2, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_3, getContext().getTheme()),
                getResources().getColor(R.color.mesh_blob_4, getContext().getTheme())};
        float[][] anchors = {
                {0.18f, 0.12f}, {0.92f, 0.28f}, {0.24f, 0.80f}, {0.85f, 0.94f}};

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < BLOB_COUNT; i++) {
            float cx = anchors[i][0] * fullW;
            float cy = anchors[i][1] * fullH;
            centerX[i] = cx;
            centerY[i] = cy;
            paint.setShader(new RadialGradient(cx, cy, radius * spread[i],
                    colors[i], 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, fullW, fullH, paint);
        }
        paint.setShader(null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mesh == null) {
            canvas.drawColor(baseColor);
            return;
        }
        float amp = 0.05f * Math.max(getWidth(), getHeight());
        float dx = (float) Math.sin(progress * 2f * Math.PI) * amp;
        float dy = (float) Math.cos(progress * 2f * Math.PI * 0.83f) * amp;

        int marginX = Math.round((mesh.getWidth() * 2 - getWidth()) / 2f);
        int marginY = Math.round((mesh.getHeight() * 2 - getHeight()) / 2f);
        src.set(0, 0, mesh.getWidth(), mesh.getHeight());
        dst.set(-marginX + dx, -marginY + dy,
                -marginX + dx + mesh.getWidth() * 2, -marginY + dy + mesh.getHeight() * 2);
        canvas.drawBitmap(mesh, src, dst, meshPaint);
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), sheenPaint);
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
                    return; // throttle: a 26 s drift does not need 120 fps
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
