package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LoadResult {

    private final List<DataSample> samples;
    private final List<ValidationError> errors;

    public LoadResult(List<DataSample> samples, List<ValidationError> errors) {
        Objects.requireNonNull(samples, "samples must not be null");
        Objects.requireNonNull(errors, "errors must not be null");
        this.samples = new ArrayList<>(samples);
        this.errors = new ArrayList<>(errors);
    }

    public List<DataSample> getSamples() {
        return new ArrayList<>(samples);
    }

    public List<ValidationError> getErrors() {
        return new ArrayList<>(errors);
    }
}
