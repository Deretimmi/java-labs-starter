package edu.course.lab05;

public enum SampleStatus {
    NEW,
    READY,
    VERIFIED,
    REJECTED;

    public static SampleStatus fromText(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim();
        for (SampleStatus status : values()) {
            if (status.name().equals(normalized)) {
                return status;
            }
        }
        return null;
    }
}
