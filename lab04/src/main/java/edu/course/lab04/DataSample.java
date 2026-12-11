package edu.course.lab04;

import java.util.Arrays;
import java.util.Objects;

public final class DataSample {

    private final String label;
    private final double[] features;

    public DataSample(String label, double[] features) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Label must not be null or blank");
        }
        if (features == null || features.length == 0) {
            throw new IllegalArgumentException("Features must not be null or empty");
        }
        this.label = label;
        this.features = Arrays.copyOf(features, features.length);
    }

    public String getLabel() {
        return label;
    }

    public double[] getFeatures() {
        return Arrays.copyOf(features, features.length);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DataSample that = (DataSample) o;
        return Objects.equals(label, that.label) && Arrays.equals(features, that.features);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(label);
        result = 31 * result + Arrays.hashCode(features);
        return result;
    }

    @Override
    public String toString() {
        return "DataSample{label='" + label + "', features=" + Arrays.toString(features) + "}";
    }
}
