package io.github.openpickup;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.widget.TextView;

/** Small view helpers; kept out of the activities so both screens stay readable. */
public final class Ui {

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    /** Paints the single-character badge with the per-site colour from the catalog. */
    public static void paintBadge(Context context, TextView badge, String colorHex) {
        int color;
        try {
            color = android.graphics.Color.parseColor(colorHex);
        } catch (RuntimeException e) {
            color = 0xFF5B615B;
        }
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        int size = dp(context, 40);
        shape.setSize(size, size);
        badge.setBackground(shape);
        badge.setTextColor(0xFFFFFFFF);
    }
}
