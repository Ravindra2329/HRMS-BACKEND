package com.example.hrms.seed.dto.attendance;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AttendanceDailyDto {
    private Long id;             // DB id of this daily record
    private String date;         // yyyy-MM-dd (server-local date)
    private String checkInAt;    // ISO-8601 instant string (nullable)
    private String checkOutAt;   // ISO-8601 instant string (nullable)
    private Integer workMinutes; // computed on checkout (nullable until then)
    private String notes;        // free text
}
