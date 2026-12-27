package com.example.factflow;

import android.content.Context;
import org.json.*;
import java.util.*;

public class Store {
    public static List<Article> read(Context c, String key) {
        List<Article> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(c.getSharedPreferences("store", 0).getString(key, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Article a = new Article();
                a.title = o.optString("title");
                a.source = o.optString("source");
                a.date = o.optString("date");
                a.image = o.optString("image");
                a.url = o.optString("url");
                a.description = o.optString("description");
                out.add(a);
            }
        } catch (JSONException ignored) { }
        return out;
    }

    // newest first, no duplicates, at most 500
    public static void save(Context c, String key, List<Article> fresh) {
        List<Article> all = new ArrayList<>(fresh);
        all.addAll(read(c, key));
        Set<String> seen = new HashSet<>();
        JSONArray arr = new JSONArray();
        for (Article a : all) {
            if (arr.length() >= 500 || !seen.add(a.title + a.date)) continue;
            try {
                arr.put(new JSONObject().put("title", a.title).put("source", a.source)
                        .put("date", a.date).put("image", a.image).put("url", a.url)
                        .put("description", a.description));
            } catch (JSONException ignored) { }
        }
        c.getSharedPreferences("store", 0).edit().putString(key, arr.toString()).apply();
    }
}
