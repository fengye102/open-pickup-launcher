package io.github.openpickup;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

/**
 * The whole product in one class: turn a {@link Site} into an on-screen pickup
 * code with the least intrusive intent that actually resolves.
 *
 * <p>Order of attempts:
 * <ol>
 *   <li>every deep link, package-scoped, only when {@code resolveActivity} agrees;</li>
 *   <li>the host app's launcher intent (AUTO only, when the site allows it);</li>
 *   <li>the web fallback, package-scoped first so a browser inside the host app
 *       wins, then any browser at all.</li>
 * </ol>
 *
 * <p>Nothing is started unless resolution succeeded first, so the UI never gets
 * an {@link ActivityNotFoundException} surprise.
 */
public final class Router {

    private static final String TAG = "OpenPickup";

    public enum Outcome { DEEP_LINK, APP, BROWSER, NOTHING }

    /** What happened, for logging, toasts and the self-check screen. */
    public static final class Result {
        public final Outcome outcome;
        public final String target;

        Result(Outcome outcome, String target) {
            this.outcome = outcome;
            this.target = target == null ? "" : target;
        }

        public boolean ok() {
            return outcome != Outcome.NOTHING;
        }

        @Override
        public String toString() {
            return outcome + " -> " + target;
        }
    }

    private Router() {
    }

    public static Result open(Context context, Site site, RouteMode mode) {
        if (site == null) {
            return new Result(Outcome.NOTHING, "");
        }
        if (mode != RouteMode.BROWSER_ONLY) {
            Result deep = tryDeepLinks(context, site);
            if (deep.ok()) {
                return deep;
            }
            if (mode == RouteMode.AUTO && site.openAppOnDeepLinkMiss) {
                Result app = tryHostApp(context, site);
                if (app.ok()) {
                    return app;
                }
            }
            if (mode == RouteMode.DEEP_LINK_ONLY) {
                Log.i(TAG, "deep-link-only mode, giving up on " + site.id);
                return new Result(Outcome.NOTHING, site.id);
            }
        }
        return tryWeb(context, site);
    }

    private static Result tryDeepLinks(Context context, Site site) {
        for (String link : site.deepLinks) {
            Uri uri;
            try {
                uri = Uri.parse(link);
            } catch (RuntimeException e) {
                continue;
            }
            if (uri.getScheme() == null) {
                continue;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            if (site.packageName != null && !site.packageName.isEmpty()) {
                intent.setPackage(site.packageName);
            }
            if (!resolves(context, intent)) {
                Log.i(TAG, "no handler for " + abbreviate(link) + " (" + site.packageName + ")");
                continue;
            }
            if (fire(context, intent)) {
                Log.i(TAG, "deep link opened: " + abbreviate(link));
                return new Result(Outcome.DEEP_LINK, link);
            }
        }
        return new Result(Outcome.NOTHING, "");
    }

    private static Result tryHostApp(Context context, Site site) {
        if (site.packageName == null || site.packageName.isEmpty()) {
            return new Result(Outcome.NOTHING, "");
        }
        Intent launch;
        try {
            launch = context.getPackageManager().getLaunchIntentForPackage(site.packageName);
        } catch (RuntimeException e) {
            launch = null;
        }
        if (launch == null) {
            Log.i(TAG, "host app not installed: " + site.packageName);
            return new Result(Outcome.NOTHING, "");
        }
        if (fire(context, launch)) {
            Log.i(TAG, "host app opened: " + site.packageName);
            return new Result(Outcome.APP, site.packageName);
        }
        return new Result(Outcome.NOTHING, "");
    }

    private static Result tryWeb(Context context, Site site) {
        if (!site.hasWebFallback()) {
            return new Result(Outcome.NOTHING, "");
        }
        Uri uri = Uri.parse(site.web);
        if (site.packageName != null && !site.packageName.isEmpty()) {
            Intent scoped = new Intent(Intent.ACTION_VIEW, uri).setPackage(site.packageName);
            if (resolves(context, scoped) && fire(context, scoped)) {
                Log.i(TAG, "web opened inside host app: " + abbreviate(site.web));
                return new Result(Outcome.BROWSER, site.web);
            }
        }
        Intent any = new Intent(Intent.ACTION_VIEW, uri);
        if (resolves(context, any) && fire(context, any)) {
            Log.i(TAG, "web opened in browser: " + abbreviate(site.web));
            return new Result(Outcome.BROWSER, site.web);
        }
        Log.w(TAG, "nothing can open " + abbreviate(site.web));
        return new Result(Outcome.NOTHING, site.web);
    }

    /** True when some activity on this device claims the intent. */
    public static boolean resolves(Context context, Intent intent) {
        try {
            return intent.resolveActivity(context.getPackageManager()) != null;
        } catch (RuntimeException e) {
            Log.w(TAG, "resolveActivity failed: " + e);
            return false;
        }
    }

    private static boolean fire(Context context, Intent intent) {
        try {
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException | SecurityException | IllegalArgumentException e) {
            Log.w(TAG, "startActivity rejected: " + e);
            return false;
        }
    }

    /** Logs stay readable even with a 4 KB deep link. */
    static String abbreviate(String s) {
        if (s == null) {
            return "";
        }
        return s.length() <= 96 ? s : s.substring(0, 96) + "...";
    }
}
