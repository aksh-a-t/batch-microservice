package com.enterprise.batch.model;

public enum FileWorkflowStatus
{
    PENDING("Pending"),
    PROCESSING("Processing"),
    SUCCESS("Success"),
    FAILED("Failed");

    private final String status;

    FileWorkflowStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public static FileWorkflowStatus fromString(String text) {
        for (FileWorkflowStatus status : FileWorkflowStatus.values()) {
            if (status.status.equalsIgnoreCase(text)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + text);
    }
}
