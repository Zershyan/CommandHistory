package io.zershyan.commandhistory.handler;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

final class History {
    static List<String> filter(List<String> lines, int limit, boolean commandsOnly, String exclusions) {
        Set<String> blocked = Arrays.stream(exclusions.toLowerCase(Locale.ROOT).split(","))
                .map(String::strip).collect(Collectors.toSet());
        LinkedHashSet<String> entries = new LinkedHashSet<>();
        for (String line : lines) {
            if (line.isBlank() || line.contains("\n") || line.contains("\r")) continue;
            String text = line.stripLeading();
            if (text.startsWith("/")) {
                String name = text.replaceFirst("^/+\\s*", "").split("\\s+", 2)[0];
                name = name.substring(name.lastIndexOf(':') + 1).toLowerCase(Locale.ROOT);
                if (blocked.contains(name)) continue;
            } else if (commandsOnly) continue;
            entries.remove(line);
            entries.add(line);
            if (entries.size() > limit) entries.remove(entries.iterator().next());
        }
        return List.copyOf(entries);
    }

    static void write(Path path, List<String> lines) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(path.getParent(), "history-", ".tmp");
        try {
            Files.write(temp, lines);
            try {
                Files.move(temp, path, REPLACE_EXISTING, ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
