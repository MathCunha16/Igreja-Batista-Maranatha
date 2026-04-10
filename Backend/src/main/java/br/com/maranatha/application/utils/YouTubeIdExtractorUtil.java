package br.com.maranatha.application.utils;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class YouTubeIdExtractorUtil {

    private YouTubeIdExtractorUtil() {}

    private static final Pattern YT_ID_EXACT = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Pattern YT_ID_ANYWHERE = Pattern.compile("(?<![A-Za-z0-9_-])([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])");

    /** Extracts a YouTube video id from either a video id or a URL. Returns null when it cannot extract a valid id. */
    public static String extract(String input) {
        String s = normalizeInput(input);
        if (s == null) return null;

        if (isExactYoutubeId(s)) return s;

        String fromUrl = extractFromYoutubeUrl(s);
        if (fromUrl != null) return fromUrl;

        String fromDecoded = extractFromDecodedText(s);
        if (fromDecoded != null) return fromDecoded;

        return findAnyId(s);
    }

    private static String normalizeInput(String input) {
        if (input == null) return null;
        String s = input.trim();
        return s.isEmpty() ? null : s;
    }

    private static boolean isExactYoutubeId(String s) {
        return s != null && YT_ID_EXACT.matcher(s).matches();
    }

    private static String extractFromYoutubeUrl(String s) {
        URI uri = tryParseUri(s);
        if (uri == null) return null;

        String host = normalizeHost(uri.getHost());
        if (!isYouTubeHost(host)) return null;

        String path = uri.getRawPath() == null ? "" : uri.getRawPath();

        String id = extractFromYoutuBe(host, path);
        if (id != null) return id;

        id = extractFromQuery(uri.getRawQuery());
        if (id != null) return id;

        return extractFromPathMarkers(path);
    }

    private static URI tryParseUri(String s) {
        try {
            // Accept URLs without a schema (e.g., youtu.be/ID) and avoid literal "http://"
            String candidate = s.contains("://") ? s : "https://" + s;
            return URI.create(candidate);
        } catch (IllegalArgumentException e) {
            // Not a valid URI; caller will fall back to regex extraction.
            return null;
        }
    }

    private static String normalizeHost(String host) {
        return host == null ? "" : host.toLowerCase();
    }

    private static boolean isYouTubeHost(String host) {
        if (host.isBlank()) return false;
        return host.equals("youtu.be") || host.endsWith(".youtu.be")
                || host.equals("youtube.com") || host.endsWith(".youtube.com")
                || host.equals("youtube-nocookie.com") || host.endsWith(".youtube-nocookie.com");
    }

    private static String extractFromYoutuBe(String host, String path) {
        if (!host.contains("youtu.be")) return null;

        for (String seg : path.split("/")) {
            if (!seg.isBlank()) {
                return isExactYoutubeId(seg) ? seg : null;
            }
        }
        return null;
    }

    // ---- Query parsing ----

    private static String extractFromQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) return null;

        ParsedQuery pq = parseQuery(rawQuery);

        if (isExactYoutubeId(pq.videoId)) return pq.videoId;

        return extractFromAttribution(pq.attributionU);
    }

    private static ParsedQuery parseQuery(String rawQuery) {
        String videoId = null;
        String attributionU = null;

        for (String part : rawQuery.split("&")) {
            if (videoId != null && attributionU != null) break;

            if (!part.isEmpty()) {
                KeyValue kv = splitAndDecode(part);
                videoId = pickVideoId(videoId, kv);
                attributionU = pickAttributionU(attributionU, kv);
            }
        }

        return new ParsedQuery(videoId, attributionU);
    }

    private static KeyValue splitAndDecode(String part) {
        int eq = part.indexOf('=');
        String k = safeDecode(eq >= 0 ? part.substring(0, eq) : part);
        String v = safeDecode(eq >= 0 ? part.substring(eq + 1) : "");
        return new KeyValue(k, v);
    }

    private static String pickVideoId(String current, KeyValue kv) {
        if (current != null) return current;
        return isVideoKey(kv.k()) ? kv.v() : null;
    }

    private static String pickAttributionU(String current, KeyValue kv) {
        if (current != null) return current;
        return "u".equals(kv.k()) ? kv.v() : null;
    }

    private record KeyValue(String k, String v) {}

    private static boolean isVideoKey(String k) {
        return "v".equals(k) || "vi".equals(k) || "video_id".equals(k);
    }

    private static String extractFromAttribution(String uParam) {
        if (uParam == null || uParam.isBlank()) return null;

        // u can be like "/watch?v=ID..." or percent-encoded
        String id = findAnyId(uParam);
        if (isExactYoutubeId(id)) return id;

        String decodedU = safeDecode(uParam);
        id = findAnyId(decodedU);
        return isExactYoutubeId(id) ? id : null;
    }

    private record ParsedQuery(String videoId, String attributionU) {}

    // ---- Path markers ----

    private static String extractFromPathMarkers(String path) {
        for (String marker : new String[]{"/embed/", "/shorts/", "/live/", "/v/", "/e/"}) {
            String id = extractAfterMarker(path, marker);
            if (id != null) return id;
        }
        return null;
    }

    private static String extractAfterMarker(String path, String marker) {
        int idx = path.indexOf(marker);
        if (idx < 0) return null;

        String rest = path.substring(idx + marker.length());
        int slash = rest.indexOf('/');
        String candidate = (slash >= 0) ? rest.substring(0, slash) : rest;

        return isExactYoutubeId(candidate) ? candidate : null;
    }

    private static String extractFromDecodedText(String s) {
        String decoded = safeDecode(s);
        if (decoded.equals(s)) return null;

        String id = findAnyId(decoded);
        return isExactYoutubeId(id) ? id : null;
    }

    private static String safeDecode(String s) {
        try {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            // If decoding fails due to malformed input, keep original content for best-effort extraction.
            return s;
        }
    }

    private static String findAnyId(String s) {
        if (s == null) return null;
        Matcher m = YT_ID_ANYWHERE.matcher(s);
        return m.find() ? m.group(1) : null;
    }
}
