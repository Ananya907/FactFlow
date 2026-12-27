package com.example.factflow;

import android.content.Context;
import android.widget.Toast;
import com.android.volley.toolbox.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class NewsApi {
    private static final String KEY = "PASTE_YOUR_NEWSAPI_KEY";
    public static final String BBC = "sources=bbc-news,cnn,reuters,associated-press,al-jazeera-english,the-times-of-india,the-hindu";

    public interface Callback { void onResult(List<Article> articles); }

    public static void load(Context c, String query, Callback cb) {
        String url = "https://newsapi.org/v2/top-headlines?" + query + "&pageSize=100&apiKey=" + KEY;
        JsonObjectRequest req = new JsonObjectRequest(url, json -> {
            List<Article> out = new ArrayList<>();
            JSONArray arr = json.optJSONArray("articles");
            for (int i = 0; arr != null && i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                Article a = new Article();
                a.title = o.optString("title");
                JSONObject s = o.optJSONObject("source");
                a.source = s == null ? "" : s.optString("name");
                a.date = format(o.optString("publishedAt"));
                a.image = o.optString("urlToImage");
                a.url = o.optString("url");
                a.description = o.isNull("description") ? "" : o.optString("description");
                out.add(a);
            }
            if (out.isEmpty()) Toast.makeText(c, "No news found", Toast.LENGTH_SHORT).show();
            Store.save(c, "news", out);
            cb.onResult(out);
        }, e -> {
            Toast.makeText(c, "Could not load news. Check internet and API key.", Toast.LENGTH_LONG).show();
            if (query.equals(BBC)) cb.onResult(Store.read(c, "news"));
        }) {
            @Override public Map<String, String> getHeaders() {
                return Collections.singletonMap("User-Agent", "FactFlow");
            }
        };
        Volley.newRequestQueue(c.getApplicationContext()).add(req);
    }

    private static String format(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(d);
        } catch (Exception e) { return ""; }
    }
}
