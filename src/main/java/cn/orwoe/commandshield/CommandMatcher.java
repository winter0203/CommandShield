package cn.orwoe.commandshield;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Matches command labels in a namespace-independent way. */
public final class CommandMatcher {
    private final Set<String> blockedCommands = new HashSet<>();
    private final Set<String> blockedNamespaces = new HashSet<>();

    public CommandMatcher(Collection<String> commands, Collection<String> namespaces) {
        if (commands != null) {
            for (String command : commands) {
                String normalized = normalizeConfiguredEntry(command);
                if (!normalized.isEmpty()) {
                    blockedCommands.add(normalized);
                }
            }
        }

        if (namespaces != null) {
            for (String namespace : namespaces) {
                if (namespace != null && !namespace.isBlank()) {
                    blockedNamespaces.add(namespace.trim()
                            .replaceAll("^:+|:+$", "")
                            .toLowerCase(Locale.ROOT));
                }
            }
        }
    }

    /**
     * Checks a full command line, a command label, or a tab-completion suggestion.
     * Examples: "/bukkit:plugins", "plugins", "minecraft:help".
     */
    public boolean isBlocked(String input) {
        String label = extractRootLabel(input);
        if (label.isEmpty()) {
            return false;
        }

        if (blockedCommands.contains(label)) {
            return true;
        }

        int namespaceSeparator = label.lastIndexOf(':');
        if (namespaceSeparator < 0) {
            return false;
        }

        String namespace = label.substring(0, namespaceSeparator);
        String command = label.substring(namespaceSeparator + 1);
        return blockedNamespaces.contains(namespace) || blockedCommands.contains(command);
    }

    /** Extracts and normalizes the first command token. */
    public static String extractRootLabel(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        String trimmed = input.strip();
        int start = 0;
        while (start < trimmed.length() && trimmed.charAt(start) == '/') {
            start++;
        }
        if (start >= trimmed.length()) {
            return "";
        }

        int end = start;
        while (end < trimmed.length() && !Character.isWhitespace(trimmed.charAt(end))) {
            end++;
        }
        return trimmed.substring(start, end).toLowerCase(Locale.ROOT);
    }

    private static String normalizeConfiguredEntry(String entry) {
        if (entry == null || entry.isBlank()) {
            return "";
        }
        return extractRootLabel(entry);
    }

    public int blockedCommandCount() {
        return blockedCommands.size();
    }

    public int blockedNamespaceCount() {
        return blockedNamespaces.size();
    }
}
