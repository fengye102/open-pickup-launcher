package io.github.openpickup;

import android.content.Context;
import android.content.Intent;

/** Intent vocabulary shared by the activity, the widget and automation tools. */
public final class Actions {

    /** adb shell am start -a io.github.openpickup.action.OPEN --es site taobao */
    public static final String OPEN = "io.github.openpickup.action.OPEN";
    public static final String EXTRA_SITE = "site";

    private Actions() {
    }

    public static Intent openSite(Context context, String siteId, int flags) {
        Intent intent = new Intent(context, HomeActivity.class);
        intent.setAction(OPEN);
        intent.putExtra(EXTRA_SITE, siteId);
        intent.addFlags(flags);
        return intent;
    }

    /** Catalog id requested by an intent, or null. Callers must whitelist it. */
    public static String siteIdOf(Intent intent) {
        if (intent == null || !OPEN.equals(intent.getAction())) {
            return null;
        }
        String id = intent.getStringExtra(EXTRA_SITE);
        return id == null ? null : id.trim();
    }
}
