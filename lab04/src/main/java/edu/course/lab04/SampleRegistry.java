package edu.course.lab04;

import java.util.HashMap;

public final class SampleRegistry {

    private final HashMap<SampleId, DataSample> samples = new HashMap<>();

    public DataSample put(SampleId id, DataSample sample) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        if (sample == null) {
            throw new IllegalArgumentException("DataSample must not be null");
        }
        return samples.put(id, sample);
    }

    public DataSample get(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return samples.get(id);
    }

    public DataSample remove(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return samples.remove(id);
    }

    public boolean containsKey(SampleId id) {
        if (id == null) {
            throw new IllegalArgumentException("SampleId must not be null");
        }
        return samples.containsKey(id);
    }

    public int size() {
        return samples.size();
    }
}
