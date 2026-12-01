package io.github.openpickup;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** One screen, one setting: how far the router may go. */
public final class SettingsActivity extends Activity {

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppTheme.wrap(base));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        Ui.applyReadingColumn(findViewById(R.id.scroll));

        setupAppearance();

        RadioGroup group = findViewById(R.id.mode_group);
        final RadioButton auto = findViewById(R.id.mode_auto);
        final RadioButton deepOnly = findViewById(R.id.mode_deep_link_only);
        final RadioButton browserOnly = findViewById(R.id.mode_browser_only);

        RouteMode current = Prefs.mode(this);
        auto.setChecked(current == RouteMode.AUTO);
        deepOnly.setChecked(current == RouteMode.DEEP_LINK_ONLY);
        browserOnly.setChecked(current == RouteMode.BROWSER_ONLY);

        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup g, int checkedId) {
                RouteMode next = checkedId == R.id.mode_deep_link_only
                        ? RouteMode.DEEP_LINK_ONLY
                        : checkedId == R.id.mode_browser_only ? RouteMode.BROWSER_ONLY : RouteMode.AUTO;
                Prefs.setMode(SettingsActivity.this, next);
            }
        });

        final TextView status = findViewById(R.id.share_status);
        refreshShareStatus(status);

        findViewById(R.id.btn_share_export).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                List<Site> sites = SiteCatalog.get(SettingsActivity.this).all();
                String token = CatalogToken.encode(sites);
                if (token.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, R.string.share_invalid, Toast.LENGTH_SHORT).show();
                    return;
                }
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                        getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("OpenPickup", token));
                }
                Toast.makeText(SettingsActivity.this,
                        getString(R.string.share_exported, sites.size()), Toast.LENGTH_SHORT).show();
                refreshShareStatus(status);
            }
        });

        findViewById(R.id.btn_share_import).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                        getSystemService(CLIPBOARD_SERVICE);
                CharSequence text = null;
                if (clipboard != null && clipboard.hasPrimaryClip()
                        && clipboard.getPrimaryClip() != null
                        && clipboard.getPrimaryClip().getItemCount() > 0) {
                    text = clipboard.getPrimaryClip().getItemAt(0).coerceToText(SettingsActivity.this);
                }
                String json = CatalogToken.decodeJson(text == null ? null : text.toString());
                List<Site> parsed = json == null
                        ? new ArrayList<Site>()
                        : SiteCatalog.parseQuietly(json);
                if (parsed.isEmpty()) {
                    Toast.makeText(SettingsActivity.this, R.string.share_invalid, Toast.LENGTH_SHORT).show();
                    return;
                }
                Prefs.setImportedCatalog(SettingsActivity.this, json);
                SiteCatalog.invalidate();
                Toast.makeText(SettingsActivity.this,
                        getString(R.string.share_imported, parsed.size(),
                                SiteCatalog.get(SettingsActivity.this).all().size()),
                        Toast.LENGTH_LONG).show();
                refreshShareStatus(status);
            }
        });

        TextView version = findViewById(R.id.build_info);
        version.setText(getString(R.string.about_body, AboutInfo.VERSION_NAME,
                SiteCatalog.get(this).all().size()));
    }

    /** Appearance: light/dark override plus the backdrop style. */
    private void setupAppearance() {
        RadioGroup themeGroup = findViewById(R.id.theme_group);
        String theme = Prefs.themeMode(this);
        ((RadioButton) findViewById(AppTheme.LIGHT.equals(theme) ? R.id.theme_light
                : AppTheme.DARK.equals(theme) ? R.id.theme_dark : R.id.theme_auto)).setChecked(true);
        themeGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                String mode = checkedId == R.id.theme_light ? AppTheme.LIGHT
                        : checkedId == R.id.theme_dark ? AppTheme.DARK : AppTheme.AUTO;
                Prefs.setThemeMode(SettingsActivity.this, mode);
                recreate();
            }
        });

        RadioGroup backdropGroup = findViewById(R.id.backdrop_group);
        boolean aurora = !"plain".equals(Prefs.backdropStyle(this));
        ((RadioButton) findViewById(aurora ? R.id.backdrop_aurora : R.id.backdrop_plain)).setChecked(true);
        backdropGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                Prefs.setBackdropStyle(SettingsActivity.this,
                        checkedId == R.id.backdrop_plain ? "plain" : "aurora");
                recreate();
            }
        });
    }

    private void refreshShareStatus(TextView status) {
        List<Site> all = SiteCatalog.get(this).all();
        int imported = SiteCatalog.parseQuietly(
                Prefs.importedCatalog(this) == null ? "" : Prefs.importedCatalog(this)).size();
        status.setText(getString(R.string.share_current, all.size(), imported));
    }
}
