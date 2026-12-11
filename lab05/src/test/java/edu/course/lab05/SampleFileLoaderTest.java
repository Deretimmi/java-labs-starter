package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SampleFileLoaderTest {

    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    @Test
    void loadsValidFileSuccessfully() throws Exception {
        Path file = tempDir.resolve("valid.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-101;cat;camera-1;128;READY",
                        "S-102;dog;camera-2;256;VERIFIED"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals(128, result.getSamples().get(0).getFeatureCount());
        assertEquals(SampleStatus.READY, result.getSamples().get(0).getStatus());
    }

    @Test
    void supportsCyrillicAndUnicodeTextInUtf8() throws Exception {
        Path file = tempDir.resolve("cyrillic.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-201;кошка-мурзик;датчик_теплицы_№1;64;NEW",
                        "S-202;日本語ラベル;sensor-α;512;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getSamples().size());
        assertEquals("кошка-мурзик", result.getSamples().get(0).getLabel());
        assertEquals("датчик_теплицы_№1", result.getSamples().get(0).getSource());
        assertEquals("日本語ラベル", result.getSamples().get(1).getLabel());
    }

    @Test
    void recordsValidationErrorWhenFieldIsEmpty() throws Exception {
        Path file = tempDir.resolve("empty-field.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-301;;camera-1;128;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("label", error.getField());
    }

    @Test
    void recordsValidationErrorWhenNumberIsInvalid() throws Exception {
        Path file = tempDir.resolve("bad-number.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-401;bird;camera-1;not_a_number;READY"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("featureCount", result.getErrors().get(0).getField());
    }

    @Test
    void recordsValidationErrorWhenStatusIsUnknown() throws Exception {
        Path file = tempDir.resolve("unknown-status.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-501;tree;lidar-1;300;UNKNOWN_STATE"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void recordsValidationErrorWhenColumnCountIsWrong() throws Exception {
        Path file = tempDir.resolve("wrong-columns.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-601;car;camera-1;100"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
    }

    @Test
    void keepsValidRowsAndCollectsErrorsForInvalidRows() throws Exception {
        Path file = tempDir.resolve("mixed.csv");
        Files.write(
                file,
                List.of(
                        HEADER,
                        "S-701;cat;cam-1;128;READY",
                        "S-702;dog;cam-2;abc;READY",
                        "S-703;;cam-3;64;NEW",
                        "S-704;fox;cam-4;256;BAD_STATUS",
                        "S-705;wolf;cam-5;512;VERIFIED"
                ),
                StandardCharsets.UTF_8
        );

        SampleFileLoader loader = new SampleFileLoader();
        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-701", result.getSamples().get(0).getId());
        assertEquals("S-705", result.getSamples().get(1).getId());

        assertEquals(3, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(4, result.getErrors().get(1).getLineNumber());
        assertEquals(5, result.getErrors().get(2).getLineNumber());
    }

    @Test
    void throwsDataLoadingExceptionWithCauseWhenFileDoesNotExist() {
        Path missingFile = tempDir.resolve("missing-file.csv");
        SampleFileLoader loader = new SampleFileLoader();

        DataLoadingException ex = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missingFile)
        );

        assertNotNull(ex.getCause());
        assertTrue(ex.getMessage().contains("missing-file.csv"));
    }
}
