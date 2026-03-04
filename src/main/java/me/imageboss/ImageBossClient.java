package me.imageboss;

import java.util.*;

/**
 * Entry point for building ImageBoss URLs.
 */
public final class ImageBossClient {

    private final String source;
    private final String baseUrl;
    private final String secret;

    private ImageBossClient(Builder builder) {
        this.source = builder.source;
        this.baseUrl = builder.baseUrl;
        this.secret = builder.secret;
    }

    public static Builder newBuilder(String source) {
        return new Builder(source);
    }

    public String createUrl(String path, Operation operation, Option... options) {
        return createUrl(path, operation, Collections.emptyMap(), options);
    }

    /**
     * Creates an ImageBoss URL with optional additional query parameters (e.g. for srcset).
     */
    public String createUrl(String path,
                            Operation operation,
                            Map<String, String> queryParams,
                            Option... options) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("path must not be empty");
        }
        if (operation == null) {
            throw new IllegalArgumentException("operation must not be null");
        }

        String canonicalPath = buildCanonicalPath(path, operation, options);

        Map<String, String> allQuery = new TreeMap<>();
        if (queryParams != null) {
            allQuery.putAll(queryParams);
        }

        // Signing (non-expiring)
        if (secret != null && !secret.isEmpty()) {
            String token = Signer.hmacSha256Hex(secret, canonicalPath);
            allQuery.put("bossToken", token);
        }

        return buildUrl(canonicalPath, allQuery);
    }

    /**
     * Builds a srcset string for fixed-dimension operations (width/height/cover)
     * using DPR descriptors (1x..5x).
     */
    public String createDprSrcset(String path,
                                  Operation operation,
                                  boolean variableQuality,
                                  Option... options) {
        return Srcset.buildDprSrcset(this, path, operation, variableQuality, Collections.emptyMap(), options);
    }

    /**
     * Builds a srcset string for fluid-width operations (typically CDN) using width descriptors.
     */
    public String createWidthSrcset(String path,
                                    Operation operation,
                                    int minWidth,
                                    int maxWidth,
                                    double tolerance,
                                    Option... options) {
        return Srcset.buildWidthSrcset(this, path, operation, minWidth, maxWidth, tolerance, Collections.emptyMap(), options);
    }

    /**
     * Creates an expiring signed URL with a given expiration time (unix timestamp in seconds).
     */
    public String createSignedUrl(String path,
                                  Operation operation,
                                  long expiresEpochSeconds,
                                  Map<String, String> queryParams,
                                  Option... options) {
        if (secret == null || secret.isEmpty()) {
            throw new IllegalStateException("Secret must be configured on the client to create signed URLs.");
        }
        String canonicalPath = buildCanonicalPath(path, operation, options);

        Map<String, String> allQuery = new TreeMap<>();
        if (queryParams != null) {
            allQuery.putAll(queryParams);
        }
        allQuery.put("expires", String.valueOf(expiresEpochSeconds));

        String payload = canonicalPath + "|" + expiresEpochSeconds;
        String token = Signer.hmacSha256Hex(secret, payload);
        allQuery.put("bossToken", token);

        return buildUrl(canonicalPath, allQuery);
    }

    private String buildCanonicalPath(String path, Operation operation, Option... options) {
        String sanitizedPath = UrlEncoding.sanitizePath(path);

        List<String> segments = new ArrayList<>();
        segments.add(source);
        segments.add(operation.asPathSegment());
        for (Option option : options) {
            if (option != null) {
                segments.add(option.asPathSegment());
            }
        }
        segments.add(sanitizedPath);

        StringBuilder sb = new StringBuilder();
        sb.append('/');
        for (int i = 0; i < segments.size(); i++) {
            if (i > 0) {
                sb.append('/');
            }
            sb.append(segments.get(i));
        }
        return sb.toString();
    }

    private String buildUrl(String canonicalPath, Map<String, String> queryParams) {
        StringBuilder sb = new StringBuilder();
        sb.append(baseUrl);
        if (!baseUrl.endsWith("/")) {
            sb.append('/');
        }
        // canonicalPath always starts with '/'
        sb.append(canonicalPath.substring(1));

        if (queryParams != null && !queryParams.isEmpty()) {
            sb.append('?');
            boolean first = true;
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                if (!first) {
                    sb.append('&');
                } else {
                    first = false;
                }
                sb.append(UrlEncoding.encodeQueryParam(entry.getKey()));
                sb.append('=');
                sb.append(UrlEncoding.encodeQueryParam(entry.getValue()));
            }
        }
        return sb.toString();
    }

    public static final class Builder {

        private final String source;
        private String baseUrl = "https://img.imageboss.me";
        private String secret;

        public Builder(String source) {
            if (source == null || source.isEmpty()) {
                throw new IllegalArgumentException("source must not be empty");
            }
            this.source = source;
        }

        public Builder baseUrl(String baseUrl) {
            if (baseUrl == null || baseUrl.isEmpty()) {
                throw new IllegalArgumentException("baseUrl must not be empty");
            }
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder secret(String secret) {
            if (secret == null || secret.isEmpty()) {
                throw new IllegalArgumentException("secret must not be empty");
            }
            this.secret = secret;
            return this;
        }

        public ImageBossClient build() {
            return new ImageBossClient(this);
        }
    }
}


