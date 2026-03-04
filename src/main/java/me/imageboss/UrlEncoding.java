package me.imageboss;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

final class UrlEncoding {

    private UrlEncoding() {
    }

    static String sanitizePath(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        String trimmed = path.startsWith("/") ? path.substring(1) : path;
        String[] segments = trimmed.split("/");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < segments.length; i++) {
            if (segments[i].isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append('/');
            }
            sb.append(encodePathSegment(segments[i]));
        }
        return sb.toString();
    }

    static String encodeQueryParam(String value) {
        if (value == null) {
            return "";
        }
        try {
            return URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 not supported", e);
        }
    }

    private static String encodePathSegment(String value) {
        try {
            // Encode everything, then restore forward slashes at caller level by splitting on "/".
            return URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20")
                    .replace("%2F", "/");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("UTF-8 not supported", e);
        }
    }
}

