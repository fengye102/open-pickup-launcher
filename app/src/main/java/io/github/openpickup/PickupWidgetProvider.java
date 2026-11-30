package io.github.openpickup;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import java.util.List;

/**
 * Home-screen widget: the first four "pickup" sites as one-tap buttons.
 * Missing sites collapse instead of showing dead buttons.
 */
public final class PickupWidgetProvider extends AppWidgetProvider {

    private static final int[] SLOTS = {R.id.widget_slot_1, R.id.widget_slot_2,
            R.id.widget_slot_3, R.id.widget_slot_4,
            R.id.widget_slot_5, R.id.widget_slot_6,
            R.id.widget_slot_7, R.id.widget_slot_8};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        List<Site> pickup = SiteCatalog.get(context).group("pickup");
        for (int appWidgetId : appWidgetIds) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_pickup);
            for (int i = 0; i < SLOTS.length; i++) {
                int slot = SLOTS[i];
                if (i >= pickup.size()) {
                    views.setViewVisibility(slot, View.GONE);
                    continue;
                }
                Site site = pickup.get(i);
                views.setTextViewText(slot, site.monogram);
                PendingIntent pending = PendingIntent.getActivity(
                        context,
                        i,
                        Actions.openSite(context, site.id, Intent.FLAG_ACTIVITY_NEW_TASK),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                views.setOnClickPendingIntent(slot, pending);
            }
            manager.updateAppWidget(appWidgetId, views);
        }
    }
}
