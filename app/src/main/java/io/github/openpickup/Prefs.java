package io.github.openpickup;

import android.content.Context;
import android.content.SharedPreferences;

/** Single source of truth for user settings. No network, no analytics. */
public final class Prefs {

    private static final String FILE = "openpickup_settings";
    private static final String KEY_MODE = "route_mode";

    private Prefs() {
    }

    private static SharedPreferences sp(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static RouteMode mode(Context context) {
        return RouteMode.fromKey(sp(context).getString(KEY_MODE, RouteMode.AUTO.key()));
    }

    public static void setMode(Context context, RouteMode mode) {
        sp(context).edit().putString(KEY_MODE, mode.key()).apply();
    }
}
