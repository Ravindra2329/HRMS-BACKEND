package com.example.hrms.seed.repository;

import com.example.hrms.seed.model.leave.LeaveRequest;
import com.example.hrms.seed.model.leave.LeaveStatus;
import com.example.hrms.seed.model.leave.LeaveType;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Objects;

public final class LeaveSpecifications {
    private LeaveSpecifications() {}

    public static Specification<LeaveRequest> forEmployee(String employeeId) {
        return (root, q, cb) -> cb.equal(root.get("forEmployeeId"), employeeId);
    }

    public static Specification<LeaveRequest> status(LeaveStatus status) {
        if (status == null) return null;
        return (root, q, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<LeaveRequest> type(LeaveType type) {
        if (type == null) return null;
        return (root, q, cb) -> cb.equal(root.get("type"), type);
    }

    /** Overlap = (fromDate <= to) AND (toDate >= from) */
    public static Specification<LeaveRequest> dateOverlaps(LocalDate from, LocalDate to) {
        if (from == null && to == null) return null;
        return (root, q, cb) -> {
            Expression<LocalDate> fromExpr = root.get("fromDate").as(LocalDate.class);
            Expression<LocalDate> toExpr   = root.get("toDate").as(LocalDate.class);

            LocalDate f = Objects.requireNonNullElse(from, LocalDate.MIN);
            LocalDate t = Objects.requireNonNullElse(to, LocalDate.MAX);

            return cb.and(
                    cb.lessThanOrEqualTo(fromExpr, t),   // fromDate <= t
                    cb.greaterThanOrEqualTo(toExpr, f)   // toDate >= f
            );
        };
    }

    public static Specification<LeaveRequest> byEmployeeIfPresent(String employeeId) {
        if (employeeId == null || employeeId.isBlank()) return null;
        return forEmployee(employeeId);
    }
}
