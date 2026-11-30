package io.github.openpickup;

import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Shareable catalog snippet.
 *
 * <p>A classmate can export the sites they care about as one short token
 * ({@code OPC1:<crc>:<base64 json>}) and paste it in the other phone. It is
 * plain text in and out: no server, no account, no permission.
 */
public final class CatalogToken {

    static final String PREFIX = "OPC1";

    private CatalogToken() {
    }

    public static String encode(List<Site> sites) {
        JSONArray array = new JSONArray();
        for (Site site : sites) {
            JSONObject o = new JSONObject();
            try {
                o.put("id", site.id);
                o.put("group", site.group);
                o.put("label", site.label);
                o.put("hint", site.hint);
                o.put("monogram", site.monogram);
                o.put("color", site.color);
                o.put("package", site.packageName);
                JSONArray links = new JSONArray();
                for (String link : site.deepLinks) {
                    links.put(link);
                }
                o.put("deepLinks", links);
                if (site.web != null) {
                    o.put("web", site.web);
                }
                o.put("openAppOnDeepLinkMiss", site.openAppOnDeepLinkMiss);
                array.put(o);
            } catch (Exception e) {
                // a site that cannot be serialised is simply left out
            }
        }
        JSONObject root = new JSONObject();
        try {
            root.put("schema", 1);
            root.put("sites", array);
        } catch (Exception e) {
            return "";
        }
        String json = root.toString();
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        CRC32 crc = new CRC32();
        crc.update(bytes, 0, bytes.length);
        return PREFIX + ":" + Long.toHexString(crc.getValue()) + ":"
                + Base64.encodeToString(bytes, Base64.NO_WRAP | Base64.URL_SAFE);
    }

    /** @return the raw catalog JSON behind a valid token, or null. */
    public static String decodeJson(String token) {
        if (token == null) {
            return null;
        }
        String[] parts = token.trim().split(":");
        if (parts.length != 3 || !PREFIX.equals(parts[0])) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.decode(parts[2], Base64.NO_WRAP | Base64.URL_SAFE);
        } catch (RuntimeException e) {
            return null;
        }
        CRC32 crc = new CRC32();
        crc.update(bytes, 0, bytes.length);
        if (!Long.toHexString(crc.getValue()).equalsIgnoreCase(parts[1])) {
            return null;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /** @return parsed sites, or an empty list when the token is not ours / is damaged. */
    public static List<Site> decode(String token) {
        List<Site> out = new ArrayList<Site>();
        if (token == null) {
            return out;
        }
        String trimmed = token.trim();
        String[] parts = trimmed.split(":");
        if (parts.length != 3 || !PREFIX.equals(parts[0])) {
            return out;
        }
        byte[] bytes;
        try {
            bytes = Base64.decode(parts[2], Base64.NO_WRAP | Base64.URL_SAFE);
        } catch (RuntimeException e) {
            return out;
        }
        CRC32 crc = new CRC32();
        crc.update(bytes, 0, bytes.length);
        if (!Long.toHexString(crc.getValue()).equalsIgnoreCase(parts[1])) {
            return out; // truncated in chat apps, or not produced by us
        }
        return SiteCatalog.parseQuietly(new String(bytes, StandardCharsets.UTF_8));
    }
}
