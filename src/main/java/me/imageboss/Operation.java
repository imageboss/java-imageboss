package me.imageboss;

/**
 * Represents the main ImageBoss operation segment in the URL path.
 * Examples: cdn, width/700, cover/300x300, cover:center/320x320.
 */
public final class Operation {

    public enum Kind {
        CDN,
        WIDTH,
        HEIGHT,
        COVER
    }

    private final String segment;
    private final Kind kind;

    private Operation(String segment, Kind kind) {
        this.segment = segment;
        this.kind = kind;
    }

    public static Operation cdn() {
        return new Operation("cdn", Kind.CDN);
    }

    public static Operation width(int width) {
        if (width <= 0) {
            throw new IllegalArgumentException("width must be > 0");
        }
        return new Operation("width/" + width, Kind.WIDTH);
    }

    public static Operation height(int height) {
        if (height <= 0) {
            throw new IllegalArgumentException("height must be > 0");
        }
        return new Operation("height/" + height, Kind.HEIGHT);
    }

    public static Operation cover(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        return new Operation("cover/" + width + "x" + height, Kind.COVER);
    }

    public static Operation coverMode(int width, int height, String mode) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("width and height must be > 0");
        }
        if (mode == null || mode.isEmpty()) {
            throw new IllegalArgumentException("mode must not be empty");
        }
        return new Operation("cover:" + mode + "/" + width + "x" + height, Kind.COVER);
    }

    String asPathSegment() {
        return segment;
    }

    Kind kind() {
        return kind;
    }
}

