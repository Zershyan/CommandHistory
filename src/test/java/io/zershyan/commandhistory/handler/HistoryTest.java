package io.zershyan.commandhistory.handler;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class HistoryTest {
    public static void main(String[] args) throws IOException {
        var input = List.of("/first", "/a", "/b", "/a", "chat", " /AuthMe:LOGIN example",
                "/L example", "/logininfo", "text\n/login example");
        assert History.filter(input, 3, true, "login, l").equals(List.of("/b", "/a", "/logininfo"));
        assert History.filter(input, 2, false, "login,l").equals(List.of("chat", "/logininfo"));
        assert History.filter(input, 0, false, "").isEmpty();
        var dir = Files.createTempDirectory("history-test");
        var file = dir.resolve("history.txt");
        try {
            History.write(file, input);
            History.write(file, List.of("/new"));
            assert Files.readAllLines(file).equals(List.of("/new"));
            try {
                History.write(file, List.of("\uD800"));
                throw new AssertionError("Invalid UTF-16 unexpectedly written");
            } catch (IOException expected) {
                assert Files.readAllLines(file).equals(List.of("/new"));
            }
        } finally {
            Files.deleteIfExists(file);
            Files.delete(dir);
        }
    }
}
