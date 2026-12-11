package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SampleFileLoader {

    private static final String EXPECTED_HEADER = "id;label;source;featureCount;status";
    private static final String SEPARATOR = ";";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult load(Path path) {
        Objects.requireNonNull(path, "path must not be null");

        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new DataLoadingException("File is empty: " + path, null);
            }
            String cleanHeader = stripBom(headerLine).trim();
            if (!EXPECTED_HEADER.equals(cleanHeader)) {
                throw new DataLoadingException(
                        "Invalid header in " + path + ": expected '" + EXPECTED_HEADER
                                + "', got '" + cleanHeader + "'",
                        null
                );
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                parseLine(line, lineNumber, samples, errors);
            }
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        return new LoadResult(samples, errors);
    }

    private void parseLine(String line, int lineNumber,
                           List<DataSample> samples, List<ValidationError> errors) {
        // limit = -1 сохраняет пустые поля в конце строки, например "S-1;cat;cam;10;"
        String[] parts = line.split(SEPARATOR, -1);
        if (parts.length != EXPECTED_COLUMNS) {
            errors.add(new ValidationError(
                    lineNumber,
                    "line",
                    "Expected " + EXPECTED_COLUMNS + " columns, got " + parts.length
            ));
            return;
        }

        String id = parts[0].trim();
        String label = parts[1].trim();
        String source = parts[2].trim();
        String featureCountRaw = parts[3].trim();
        String statusRaw = parts[4].trim();

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "id must not be empty"));
            return;
        }
        if (label.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "label", "label must not be empty"));
            return;
        }
        if (source.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "source", "source must not be empty"));
            return;
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(featureCountRaw);
        } catch (NumberFormatException ex) {
            errors.add(new ValidationError(
                    lineNumber,
                    "featureCount",
                    "Invalid integer: '" + featureCountRaw + "'"
            ));
            return;
        }

        if (featureCount <= 0) {
            errors.add(new ValidationError(
                    lineNumber,
                    "featureCount",
                    "featureCount must be positive"
            ));
            return;
        }

        SampleStatus status = SampleStatus.fromText(statusRaw);
        if (status == null) {
            errors.add(new ValidationError(
                    lineNumber,
                    "status",
                    "Unknown status: '" + statusRaw + "'"
            ));
            return;
        }

        samples.add(new DataSample(id, label, source, featureCount, status));
    }

    private String stripBom(String text) {
        if (!text.isEmpty() && text.charAt(0) == '\uFEFF') {
            return text.substring(1);
        }
        return text;
    }
}
