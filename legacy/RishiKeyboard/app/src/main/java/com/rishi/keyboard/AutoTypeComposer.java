package com.rishi.keyboard;

import java.util.ArrayList;
import java.util.List;

/** Shared formatting rules for settings preview-independent keyboard output. */
public final class AutoTypeComposer {
    private AutoTypeComposer() {}

    public static String tag(String prefix, String name) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) return "";
        String cleanPrefix = prefix == null ? "" : prefix.trim();
        if (cleanPrefix.isEmpty()) cleanPrefix = "";
        return cleanPrefix + (cleanPrefix.endsWith("@") ? "" : "@") + cleanName;
    }

    public static String composeLine(String prefix, String name, String header, String message,
                                     boolean includeName, boolean includeHeader) {
        List<String> parts = new ArrayList<>();
        if (includeName) {
            String tagged = tag(prefix, name);
            if (!tagged.isEmpty()) parts.add(tagged);
        }
        if (includeHeader && header != null && !header.trim().isEmpty()) parts.add(header.trim());
        if (message != null && !message.trim().isEmpty()) parts.add(message.trim());
        return join(parts, " ");
    }

    public static String joinTags(String prefix, List<String> names) {
        StringBuilder result = new StringBuilder();
        if (names != null) {
            for (String name : names) {
                String tag = tag(prefix, name);
                if (!tag.isEmpty()) result.append(tag).append(' ');
            }
        }
        return result.toString();
    }

    private static String join(List<String> parts, String separator) {
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (result.length() > 0) result.append(separator);
            result.append(part);
        }
        return result.toString();
    }
}
