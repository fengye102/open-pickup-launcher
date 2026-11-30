package io.github.openpickup;

import java.util.Locale;

/** How aggressively the router should chase a pickup code. */
public enum RouteMode {

    /** Deep link, then the host app, then the browser. */
    AUTO,
    /** Only deep links; never open the app blindly, never open a browser. */
    DEEP_LINK_ONLY,
    /** Skip the host app entirely and go straight to the web fallback. */
    BROWSER_ONLY;

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static RouteMode fromKey(String key) {
        if (key != null) {
            for (RouteMode m : values()) {
                if (m.key().equals(key)) {
                    return m;
                }
            }
        }
        return AUTO;
    }
}
