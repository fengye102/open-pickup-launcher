package io.github.openpickup;

import android.content.Context;
import android.content.res.Configuration;

/**
 * Applies the user's light/dark choice on top of the system setting.
 *
 * <p>Framework-only approach: rewrite {@code uiMode} in the base context's
 * configuration, so both resource qualifiers ({@code values-night}) and system
 * widgets follow along without AndroidX AppCompat.
 */
public final class AppTheme {

    public static final String AUTO = "auto";
    public static final String LIGHT = "light";
    public static final String DARK = "dark";

    private AppTheme() {
    }

    /** Wrap the activity base context so the whole activity tree sees the chosen mode. */
    public static Context wrap(Context base) {
        String mode = Prefs.themeMode(base);
        int wanted;
        if (LIGHT.equals(mode)) {
            wanted = Configuration.UI_MODE_NIGHT_NO;
        } else if (DARK.equals(mode)) {
            wanted = Configuration.UI_MODE_NIGHT_YES;
        } else {
            return base;
        }
        Configuration config = new Configuration(base.getResources().getConfiguration());
        int current = config.uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (current == wanted) {
            return base;
        }
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | wanted;
        return base.createConfigurationContext(config);
    }
}
