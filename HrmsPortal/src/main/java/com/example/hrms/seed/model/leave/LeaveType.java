// src/main/java/com/example/hrms/leaves/LeaveType.java
package com.example.hrms.seed.model.leave;

public enum LeaveType {
    CASUAL, SICK, EARNED, UNPAID, MATERNITY, PATERNITY, COMPOFF, OTHER;

    public static LeaveType fromClient(String s) {
        if (s == null) return OTHER;
        switch (s.trim().toLowerCase()) {
            case "casual": return CASUAL;
            case "sick": return SICK;
            case "earned": return EARNED;
            case "unpaid": return UNPAID;
            case "maternity": return MATERNITY;
            case "paternity": return PATERNITY;
            case "comp off":
            case "comp_off":
            case "compoff": return COMPOFF;
            default: return OTHER;
        }
    }
}
