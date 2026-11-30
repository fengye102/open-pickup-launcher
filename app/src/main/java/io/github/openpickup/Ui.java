package io.github.openpickup;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

/** View helpers shared by both screens: glass badges and liquid press feedback. */
public final class Ui {

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    /**
     * The site badge: a coloured orb with a top-down specular sheen, so it reads
     * as a small piece of coloured glass rather than a flat chip.
     */
    public static void paintBadge(Context context, TextView badge, String colorHex) {
        int base;
        try {
            base = Color.parseColor(colorHex);
        } catch (RuntimeException e) {
            base = 0xFF5B615B;
        }
        GradientDrawable orb = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{lighten(base, 0.28f), base, darken(base, 0.18f)});
        orb.setShape(GradientDrawable.OVAL);
        orb.setStroke(dp(context, 1f), 0x66FFFFFF);

        GradientDrawable sheen = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x59FFFFFF, 0x00FFFFFF});
        sheen.setShape(GradientDrawable.OVAL);

        LayerDrawable layers = new LayerDrawable(new android.graphics.drawable.Drawable[]{orb, sheen});
        badge.setBackground(layers);
        badge.setTextColor(0xFFFFFFFF);
    }

    /**
     * Keeps the reading column comfortable on tablets and in landscape: the
     * glass stack never stretches wider than 560dp, it just gets centred.
     */
    public static void applyReadingColumn(View scroll) {
        if (scroll == null) {
            return;
        }
        Context context = scroll.getContext();
        int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
        int side = Math.max(dp(context, 18), (screenWidth - dp(context, 560)) / 2);
        scroll.setPadding(side, scroll.getPaddingTop(), side, scroll.getPaddingBottom());
    }

    /** iOS-style press: the surface dips slightly and springs back. */
    public static void liquidPress(final View view) {
        view.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(0.972f).scaleY(0.972f)
                                .setDuration(110).start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1f).scaleY(1f)
                                .setDuration(240).start();
                        break;
                    default:
                        break;
                }
                return false;
            }
        });
    }

    static int lighten(int color, float amount) {
        return blend(color, Color.WHITE, amount);
    }

    static int darken(int color, float amount) {
        return blend(color, Color.BLACK, amount);
    }

    private static int blend(int from, int to, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        int r = (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * a);
        int g = (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * a);
        int b = (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * a);
        return Color.argb(Color.alpha(from), r, g, b);
    }
}
