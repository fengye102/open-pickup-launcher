package io.github.openpickup;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads the site catalog from {@code assets/sites.json}.
 *
 * <p>The catalog is data, not code: shipping a new pickup provider is a JSON
 * pull request, no Java change. A tiny built-in fallback keeps the launcher
 * usable even if the asset is missing or malformed.
 */
public final class SiteCatalog {

    private static final String TAG = "OpenPickup";
    private static final String ASSET = "sites.json";

    private static final String FALLBACK_JSON = "{"
            + "\"schema\":1,\"sites\":["
            + "{\"id\":\"taobao\",\"group\":\"pickup\",\"label\":\"淘宝\",\"hint\":\"取件码\","
            + "\"monogram\":\"淘\",\"color\":\"#FF5000\",\"package\":\"com.taobao.taobao\","
            + "\"deepLinks\":[\"taobao://m.taobao.com\"],\"web\":\"https://www.taobao.com/\"},"
            + "{\"id\":\"cainiao\",\"group\":\"pending\",\"label\":\"菜鸟\",\"hint\":\"取件\","
            + "\"monogram\":\"菜\",\"color\":\"#1F7AFF\",\"package\":\"com.cainiao.wireless\","
            + "\"deepLinks\":[],\"web\":\"https://www.cainiao.com/\"}]}";

    private static SiteCatalog cached;

    private final List<Site> sites;

    private SiteCatalog(List<Site> sites) {
        this.sites = Collections.unmodifiableList(sites);
    }

    public static synchronized SiteCatalog get(Context context) {
        if (cached == null) {
            cached = load(context.getApplicationContext());
        }
        return cached;
    }

    /** Drops the in-memory catalog so imported sites show up immediately. */
    public static synchronized void invalidate() {
        cached = null;
    }

    private static SiteCatalog load(Context context) {
        String json = readAsset(context);
        List<Site> parsed = parseQuietly(json);
        if (parsed.isEmpty()) {
            Log.w(TAG, "asset " + ASSET + " unusable, using built-in fallback");
            parsed = parseQuietly(FALLBACK_JSON);
        }
        List<Site> merged = mergeImported(context, parsed);
        Log.i(TAG, "catalog loaded: " + merged.size() + " sites");
        return new SiteCatalog(merged);
    }

    /** Imported entries overwrite asset entries with the same id, new ids are appended. */
    private static List<Site> mergeImported(Context context, List<Site> base) {
        String imported = Prefs.importedCatalog(context);
        if (imported == null || imported.trim().isEmpty()) {
            return base;
        }
        List<Site> extra = parseQuietly(imported);
        if (extra.isEmpty()) {
            return base;
        }
        List<Site> merged = new ArrayList<Site>(base);
        for (Site site : extra) {
            int index = -1;
            for (int i = 0; i < merged.size(); i++) {
                if (merged.get(i).id.equals(site.id)) {
                    index = i;
                    break;
                }
            }
            if (index >= 0) {
                merged.set(index, site);
            } else {
                merged.add(site);
            }
        }
        return merged;
    }

    private static String readAsset(Context context) {
        try (InputStream in = context.getAssets().open(ASSET)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        } catch (IOException e) {
            Log.w(TAG, "cannot read " + ASSET + ": " + e);
            return null;
        }
    }

    static List<Site> parseQuietly(String json) {
        List<Site> out = new ArrayList<Site>();
        if (json == null) {
            return out;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONArray array = root.optJSONArray("sites");
            if (array == null) {
                return out;
            }
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.optJSONObject(i);
                if (o == null) {
                    continue;
                }
                String id = o.optString("id", "").trim();
                String label = o.optString("label", "").trim();
                if (id.isEmpty() || label.isEmpty()) {
                    Log.w(TAG, "skipping site without id/label at index " + i);
                    continue;
                }
                List<String> links = new ArrayList<String>();
                JSONArray deep = o.optJSONArray("deepLinks");
                for (int j = 0; deep != null && j < deep.length(); j++) {
                    String link = deep.optString(j, "").trim();
                    if (!link.isEmpty()) {
                        links.add(link);
                    }
                }
                String web = o.optString("web", "").trim();
                out.add(new Site(
                        id,
                        o.optString("group", "pickup"),
                        label,
                        o.optString("hint", ""),
                        o.optString("monogram", ""),
                        o.optString("color", ""),
                        o.optString("package", ""),
                        links,
                        web.isEmpty() ? null : web,
                        o.optBoolean("openAppOnDeepLinkMiss", true)));
            }
        } catch (Exception e) {
            Log.w(TAG, "catalog parse failed: " + e);
        }
        return out;
    }

    public List<Site> all() {
        return sites;
    }

    public List<Site> group(String group) {
        List<Site> out = new ArrayList<Site>();
        for (Site s : sites) {
            if (group.equals(s.group)) {
                out.add(s);
            }
        }
        return out;
    }

    /** Whitelist lookup: intent extras can only ever name a catalogued site. */
    public Site byId(String id) {
        if (id == null) {
            return null;
        }
        for (Site s : sites) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return null;
    }
}
