package io.github.openpickup;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

/** One screen, one setting: how far the router may go. */
public final class SettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_settings);
        Ui.applyReadingColumn(findViewById(R.id.scroll));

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

        TextView version = findViewById(R.id.build_info);
        version.setText(getString(R.string.about_body, AboutInfo.VERSION_NAME,
                SiteCatalog.get(this).all().size()));
    }
}
