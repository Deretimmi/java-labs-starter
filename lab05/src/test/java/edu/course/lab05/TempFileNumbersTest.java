package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TempFileNumbersTest {

    @TempDir
    Path tempDir;

    @Test
    void readsUtf8FileAndParsesNumbersWithLoop() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "20", "30"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("10", "20", "30"), lines);

        int sum = 0;
        for (int i = 0; i < lines.size(); i++) {
            sum += Integer.parseInt(lines.get(i));
        }
        assertEquals(60, sum);
    }

    @Test
    void throwsNumberFormatExceptionForInvalidLine() throws IOException {
        Path file = tempDir.resolve("bad-numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("10", "bad", "20"), lines);

        assertThrows(NumberFormatException.class, () -> {
            for (int i = 0; i < lines.size(); i++) {
                Integer.parseInt(lines.get(i));
            }
        });
    }
}
