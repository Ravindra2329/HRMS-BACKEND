// src/main/java/com/example/hrms/leaves/LeaveStatus.java
package com.example.hrms.seed.model.leave;

public enum LeaveStatus {
    SUBMITTED, PENDING, APPROVED, REJECTED, CANCELLED;

    public static LeaveStatus defaultStatus() { return PENDING; }
}
