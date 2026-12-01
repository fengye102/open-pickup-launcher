package io.github.openpickup;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.LinkedHashSet;
import java.util.Set;

/** Single source of truth for user settings. No network, no analytics. */
public final class Prefs {

    private static final String FILE = "openpickup_settings";
    private static final String KEY_MODE = "route_mode";
    private static final String KEY_FAVORITES = "favorites";
    private static final String KEY_IMPORTED = "imported_sites";
    private static final String KEY_THEME = "theme_mode";
    private static final String KEY_BACKDROP = "backdrop_style";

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

    /** Favourite site ids, shown first inside their group. */
    public static Set<String> favorites(Context context) {
        Set<String> stored = sp(context).getStringSet(KEY_FAVORITES, null);
        // always hand out a mutable copy: the caller toggles this set
        return stored == null ? new LinkedHashSet<String>() : new LinkedHashSet<String>(stored);
    }

    public static boolean isFavorite(Context context, String siteId) {
        return favorites(context).contains(siteId);
    }

    public static void toggleFavorite(Context context, String siteId) {
        Set<String> next = favorites(context);
        if (!next.remove(siteId)) {
            next.add(siteId);
        }
        sp(context).edit().putStringSet(KEY_FAVORITES, next).apply();
    }

    /** "auto" | "light" | "dark" */
    public static String themeMode(Context context) {
        return sp(context).getString(KEY_THEME, "auto");
    }

    public static void setThemeMode(Context context, String mode) {
        sp(context).edit().putString(KEY_THEME, mode).apply();
    }

    /** "aurora" (soft glows) | "plain" (flat, near-black/white) */
    public static String backdropStyle(Context context) {
        return sp(context).getString(KEY_BACKDROP, "aurora");
    }

    public static void setBackdropStyle(Context context, String style) {
        sp(context).edit().putString(KEY_BACKDROP, style).apply();
    }

    /** Catalog entries imported from a shared token; they live on top of the asset catalog. */
    public static String importedCatalog(Context context) {
        return sp(context).getString(KEY_IMPORTED, null);
    }

    public static void setImportedCatalog(Context context, String json) {
        sp(context).edit().putString(KEY_IMPORTED, json).apply();
    }
}
