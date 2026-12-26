package com.example.youtubesearch;

import android.net.Uri;
import android.text.Html;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public final class YouTubeApi {
    private YouTubeApi() {}
    public static class ApiException extends Exception {
        public final int status;
        ApiException(int status) { super("YouTube API error: " + status); this.status = status; }
    }
    public static List<Video> search(String query, String order, String key) throws Exception {
        String url = Uri.parse("https://www.googleapis.com/youtube/v3/search").buildUpon()
            .appendQueryParameter("part", "snippet").appendQueryParameter("type", "video")
            .appendQueryParameter("q", query).appendQueryParameter("maxResults", "25")
            .appendQueryParameter("order", order).appendQueryParameter("key", key).build().toString();
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(15000); conn.setReadTimeout(20000); conn.setRequestMethod("GET");
        try {
            int code = conn.getResponseCode();
            if (code != 200) throw new ApiException(code);
            StringBuilder body = new StringBuilder();
            try (InputStream in = conn.getInputStream(); BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String line; while ((line = r.readLine()) != null) body.append(line);
            }
            JsonObject root = JsonParser.parseString(body.toString()).getAsJsonObject();
            JsonArray items = root.getAsJsonArray("items");
            List<Video> result = new ArrayList<>();
            if (items == null) return result;
            for (JsonElement item : items) {
                JsonObject obj = item.getAsJsonObject();
                JsonObject id = obj.getAsJsonObject("id"), s = obj.getAsJsonObject("snippet");
                if (id == null || s == null) continue;
                Video v = new Video(); v.id = str(id, "videoId");
                if (v.id.isEmpty()) continue;
                v.title = decode(str(s, "title")); v.description = decode(str(s, "description"));
                v.channelTitle = decode(str(s, "channelTitle")); v.publishedAt = str(s, "publishedAt");
                JsonObject thumbs = s.getAsJsonObject("thumbnails");
                if (thumbs != null) {
                    JsonObject thumb = thumbs.getAsJsonObject("medium");
                    if (thumb == null) thumb = thumbs.getAsJsonObject("default");
                    if (thumb != null) v.thumbnail = str(thumb, "url");
                }
                result.add(v);
            }
            return result;
        } finally { conn.disconnect(); }
    }
    private static String str(JsonObject obj, String key) {
        JsonElement e = obj.get(key); return e == null || e.isJsonNull() ? "" : e.getAsString();
    }
    private static String decode(String s) { return Html.fromHtml(s, Html.FROM_HTML_MODE_LEGACY).toString(); }
}
