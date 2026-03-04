package me.imageboss;

/**
 * Represents an additional ImageBoss path option, encoded as a path segment.
 * Examples: format:auto, blur:4, fp-z:2, face-index:1.
 */
public final class Option {

    private final String segment;

    private Option(String segment) {
        this.segment = segment;
    }

    public static Option of(String key, String value) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("key must not be empty");
        }
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("value must not be empty");
        }
        return new Option(key + ":" + value);
    }

    public static Option formatAuto() {
        return of("format", "auto");
    }

    public static Option blur(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("blur amount must be >= 0");
        }
        return of("blur", String.valueOf(amount));
    }

    public static Option download() {
        return of("download", "1");
    }

    public static Option downloadFilename(String filename) {
        if (filename == null || filename.isEmpty()) {
            throw new IllegalArgumentException("filename must not be empty");
        }
        return of("download", filename);
    }

    String asPathSegment() {
        return segment;
    }
}

