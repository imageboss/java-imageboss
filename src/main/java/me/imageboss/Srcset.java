package me.imageboss;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class Srcset {

    private static final int DEFAULT_MIN_WIDTH = 100;
    private static final int DEFAULT_MAX_WIDTH = 8192;
    private static final double DEFAULT_TOLERANCE = 0.08;

    private Srcset() {
    }

    static String buildDprSrcset(ImageBossClient client,
                                 String path,
                                 Operation operation,
                                 boolean variableQuality,
                                 Map<String, String> baseQuery,
                                 Option... options) {
        List<String> entries = new ArrayList<>();
        for (int dpr = 1; dpr <= 5; dpr++) {
            Map<String, String> query = new HashMap<>();
            if (baseQuery != null) {
                query.putAll(baseQuery);
            }
            query.put("dpr", String.valueOf(dpr));
            if (variableQuality) {
                int q = qualityForDpr(dpr);
                query.put("q", String.valueOf(q));
            }
            String url = client.createUrl(path, operation, query, options);
            entries.add(url + " " + dpr + "x");
        }
        return String.join(",\n", entries);
    }

    static String buildWidthSrcset(ImageBossClient client,
                                   String path,
                                   Operation operation,
                                   int minWidth,
                                   int maxWidth,
                                   double tolerance,
                                   Map<String, String> baseQuery,
                                   Option... options) {
        int effectiveMin = minWidth > 0 ? minWidth : DEFAULT_MIN_WIDTH;
        int effectiveMax = maxWidth > 0 ? maxWidth : DEFAULT_MAX_WIDTH;
        double effectiveTol = tolerance > 0 ? tolerance : DEFAULT_TOLERANCE;

        List<Integer> widths = targetWidths(effectiveMin, effectiveMax, effectiveTol);
        List<String> entries = new ArrayList<>();
        for (int w : widths) {
            Map<String, String> query = new HashMap<>();
            if (baseQuery != null) {
                query.putAll(baseQuery);
            }
            query.put("w", String.valueOf(w));
            String url = client.createUrl(path, operation, query, options);
            entries.add(url + " " + w + "w");
        }
        return String.join(",\n", entries);
    }

    private static int qualityForDpr(int dpr) {
        switch (dpr) {
            case 1:
                return 75;
            case 2:
                return 50;
            case 3:
                return 35;
            case 4:
                return 23;
            case 5:
            default:
                return 20;
        }
    }

    static List<Integer> targetWidths(int minWidth, int maxWidth, double tolerance) {
        List<Integer> widths = new ArrayList<>();
        if (minWidth <= 0 || maxWidth <= 0 || minWidth > maxWidth) {
            return widths;
        }

        double current = minWidth;
        widths.add(minWidth);
        while (true) {
            double next = current * (1 + 2 * tolerance);
            int rounded = (int) Math.round(next);
            if (rounded <= widths.get(widths.size() - 1)) {
                rounded = widths.get(widths.size() - 1) + 1;
            }
            if (rounded >= maxWidth) {
                if (widths.get(widths.size() - 1) != maxWidth) {
                    widths.add(maxWidth);
                }
                break;
            } else {
                widths.add(rounded);
                current = rounded;
            }
        }
        return widths;
    }
}

