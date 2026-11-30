package io.github.openpickup;

import java.util.Collections;
import java.util.List;

/**
 * One pickup destination, loaded from assets/sites.json.
 *
 * <p>Immutable value object: a site knows which host app can show its pickup
 * code (deep links, best first) and which web page is the browser fallback.
 */
public final class Site {

    public final String id;
    /** "pickup" (取件码) or "pending" (待取快递); used purely for UI grouping. */
    public final String group;
    public final String label;
    public final String hint;
    /** Single-character badge text drawn in the row icon. */
    public final String monogram;
    /** Badge colour, "#RRGGBB". Falls back to the theme accent when unparsable. */
    public final String color;
    public final String packageName;
    public final List<String> deepLinks;
    /** Browser fallback; may be null for app-only sites. */
    public final String web;
    /** When every deep link fails, still open the host app instead of the browser. */
    public final boolean openAppOnDeepLinkMiss;

    Site(String id, String group, String label, String hint, String monogram, String color,
         String packageName, List<String> deepLinks, String web, boolean openAppOnDeepLinkMiss) {
        this.id = id;
        this.group = group == null || group.isEmpty() ? "pickup" : group;
        this.label = label;
        this.hint = hint == null ? "" : hint;
        this.monogram = monogram == null || monogram.isEmpty() ? "#" : monogram;
        this.color = color == null ? "" : color;
        this.packageName = packageName;
        this.deepLinks = deepLinks == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(deepLinks);
        this.web = web;
        this.openAppOnDeepLinkMiss = openAppOnDeepLinkMiss;
    }

    boolean hasWebFallback() {
        return web != null && !web.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Site{" + id + ", " + label + ", " + deepLinks.size() + " deepLinks}";
    }
}
