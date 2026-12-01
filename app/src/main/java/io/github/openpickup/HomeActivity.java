package io.github.openpickup;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Home screen: one tappable row per catalogued site, grouped into
 * "取件码" and "待取快递".
 *
 * <p>Also the automation entry point: an intent with action
 * {@code io.github.openpickup.action.OPEN} and extra {@code site} routes
 * immediately and finishes, without ever showing this screen.
 */
public final class HomeActivity extends Activity {

    private static final String TAG = "OpenPickup";

    private SiteCatalog catalog;
    private LinearLayout list;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppTheme.wrap(base));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        catalog = SiteCatalog.get(this);
        if (handleOpenIntent(getIntent())) {
            return;
        }
        setContentView(R.layout.activity_home);
        list = findViewById(R.id.site_list);
        Ui.applyReadingColumn(findViewById(R.id.scroll));
        findViewById(R.id.btn_settings).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
            }
        });
        findViewById(R.id.btn_self_check).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSelfCheck();
            }
        });
        render();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (!handleOpenIntent(intent)) {
            render();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (list != null) {
            render();
        }
    }

    /**
     * @return true when the intent asked for a site and the work is done, so the
     *         caller must not draw the home screen.
     */
    private boolean handleOpenIntent(Intent intent) {
        String id = Actions.siteIdOf(intent);
        if (id == null) {
            return false;
        }
        Site site = catalog.byId(id);
        if (site == null) {
            Log.w(TAG, "intent named an unknown site: " + Router.abbreviate(id));
            Toast.makeText(this, getString(R.string.toast_unknown_site, id), Toast.LENGTH_SHORT).show();
            return false;
        }
        Router.Result result = Router.open(this, site, Prefs.mode(this));
        if (!result.ok()) {
            Toast.makeText(this, getString(R.string.toast_nothing_opens, site.label),
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        finish();
        return true;
    }

    private void render() {
        list.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        RouteMode mode = Prefs.mode(this);
        for (String group : new String[]{"pickup", "pending"}) {
            List<Site> sites = preferFavorites(catalog.group(group));
            if (sites.isEmpty()) {
                continue;
            }
            TextView header = (TextView) inflater.inflate(R.layout.row_header, list, false);
            String name = getString("pickup".equals(group) ? R.string.group_pickup : R.string.group_pending);
            header.setText(name + "  ·  " + sites.size());
            list.addView(header);
            for (Site site : sites) {
                list.addView(buildRow(inflater, site, mode));
            }
        }
        TextView footer = (TextView) inflater.inflate(R.layout.row_header, list, false);
        footer.setText(getString(R.string.mode_banner, modeLabel(mode)));
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        footer.setTextColor(getColor(R.color.text_tertiary));
        list.addView(footer);
    }

    private View buildRow(LayoutInflater inflater, final Site site, RouteMode mode) {
        View row = inflater.inflate(R.layout.row_site, list, false);
        TextView badge = row.findViewById(R.id.row_monogram);
        TextView title = row.findViewById(R.id.row_label);
        TextView hint = row.findViewById(R.id.row_hint);
        Ui.paintBadge(this, badge, site.color);
        badge.setText(site.monogram);
        title.setText(site.label);
        hint.setText(site.hint);
        row.findViewById(R.id.row_star).setVisibility(
                Prefs.isFavorite(this, site.id) ? View.VISIBLE : View.GONE);
        Ui.liquidPress(row);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Router.Result result = Router.open(HomeActivity.this, site, Prefs.mode(HomeActivity.this));
                if (result.ok()) {
                    finish();
                } else {
                    Toast.makeText(HomeActivity.this,
                            getString(R.string.toast_nothing_opens, site.label), Toast.LENGTH_SHORT).show();
                }
            }
        });
        row.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showRowMenu(site);
                return true;
            }
        });
        return row;
    }

    /** Favourites float to the top of their group, order otherwise untouched. */
    private List<Site> preferFavorites(List<Site> sites) {
        List<Site> pinned = new ArrayList<Site>();
        List<Site> rest = new ArrayList<Site>();
        for (Site site : sites) {
            (Prefs.isFavorite(this, site.id) ? pinned : rest).add(site);
        }
        pinned.addAll(rest);
        return pinned;
    }

    /** Long press: favourite it, inspect targets, or grab the raw link. */
    private void showRowMenu(final Site site) {
        final boolean favorite = Prefs.isFavorite(this, site.id);
        final String[] actions = {
                getString(favorite ? R.string.menu_unfavorite : R.string.menu_favorite),
                getString(R.string.menu_pick_target),
                getString(R.string.menu_copy_link)};
        new AlertDialog.Builder(this)
                .setTitle(site.label)
                .setItems(actions, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        if (which == 0) {
                            Prefs.toggleFavorite(HomeActivity.this, site.id);
                            render();
                        } else if (which == 1) {
                            showTargetPicker(site);
                        } else {
                            copyFirstLink(site);
                        }
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void copyFirstLink(Site site) {
        String link = site.deepLinks.isEmpty() ? site.web : site.deepLinks.get(0);
        if (link == null || link.isEmpty()) {
            Toast.makeText(this, R.string.toast_no_link, Toast.LENGTH_SHORT).show();
            return;
        }
        android.content.ClipboardManager clipboard =
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(site.label, link));
            Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show();
        }
    }

    /** Long press: pick one specific target, e.g. to debug a new deep link. */
    private void showTargetPicker(final Site site) {
        final List<String> targets = new ArrayList<String>();
        final List<Integer> kinds = new ArrayList<Integer>();
        for (String link : site.deepLinks) {
            targets.add(getString(R.string.target_deep_link, abbreviateScheme(link)));
            kinds.add(0);
        }
        if (site.hasWebFallback()) {
            targets.add(getString(R.string.target_web, hostOf(site.web)));
            kinds.add(1);
        }
        if (targets.isEmpty()) {
            Toast.makeText(this, R.string.toast_nothing_opens_generic, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.picker_title, site.label))
                .setItems(targets.toArray(new String[0]), new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int which) {
                        boolean web = kinds.get(which) == 1;
                        String raw = web ? site.web : site.deepLinks.get(deepIndexOf(kinds, which));
                        openRaw(raw, web ? null : site.packageName);
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static int deepIndexOf(List<Integer> kinds, int which) {
        int seen = 0;
        for (int i = 0; i < which; i++) {
            if (kinds.get(i) == 0) {
                seen++;
            }
        }
        return seen;
    }

    private void openRaw(String raw, String scopedPackage) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(raw));
            if (scopedPackage != null) {
                intent.setPackage(scopedPackage);
            }
            startActivity(intent);
        } catch (ActivityNotFoundException | IllegalArgumentException e) {
            Toast.makeText(this, R.string.toast_nothing_opens_generic, Toast.LENGTH_SHORT).show();
        }
    }

    /** Reports, per site, what this device can actually do right now. */
    private void showSelfCheck() {
        StringBuilder sb = new StringBuilder();
        Context ctx = this;
        int ready = 0;
        for (Site site : catalog.all()) {
            boolean appInstalled = false;
            try {
                appInstalled = ctx.getPackageManager().getLaunchIntentForPackage(site.packageName) != null;
            } catch (RuntimeException ignored) {
                // a malformed package name in a community catalog must not crash the report
            }
            int deepOk = 0;
            for (String link : site.deepLinks) {
                Intent probe = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                if (site.packageName != null && !site.packageName.isEmpty()) {
                    probe.setPackage(site.packageName);
                }
                if (Router.resolves(ctx, probe)) {
                    deepOk++;
                }
            }
            if (deepOk > 0) {
                ready++;
            }
            sb.append(site.label).append(" (").append(site.id).append(")\n")
                    .append("  App: ").append(appInstalled ? getString(R.string.state_yes) : getString(R.string.state_no))
                    .append("   DeepLink: ").append(deepOk).append('/').append(site.deepLinks.size())
                    .append("   Web: ").append(site.hasWebFallback() ? getString(R.string.state_yes) : getString(R.string.state_no))
                    .append("\n");
        }
        sb.append('\n').append(getString(R.string.self_check_summary, ready, catalog.all().size()));
        new AlertDialog.Builder(this)
                .setTitle(R.string.self_check_title)
                .setMessage(sb.toString())
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private String modeLabel(RouteMode mode) {
        switch (mode) {
            case DEEP_LINK_ONLY:
                return getString(R.string.mode_deep_link_only);
            case BROWSER_ONLY:
                return getString(R.string.mode_browser_only);
            default:
                return getString(R.string.mode_auto);
        }
    }

    private static String abbreviateScheme(String link) {
        int idx = link.indexOf("://");
        return idx > 0 ? link.substring(0, Math.min(link.length(), idx + 3)) + "..." : link;
    }

    private static String hostOf(String url) {
        try {
            String host = Uri.parse(url).getHost();
            return host == null ? url : host;
        } catch (RuntimeException e) {
            return url;
        }
    }
}
