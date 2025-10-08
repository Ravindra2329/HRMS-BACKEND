package com.example.hrms.seed.service;

import com.example.hrms.seed.dto.leave.ApplyLeaveRequest;
import com.example.hrms.seed.dto.leave.LeaveQuery;
import com.example.hrms.seed.dto.leave.LeaveResponse;
import com.example.hrms.seed.model.leave.LeaveRequest;
import com.example.hrms.seed.model.leave.LeaveStatus;
import com.example.hrms.seed.model.leave.RequestSource;
import com.example.hrms.seed.repository.LeaveRequestRepository;
import com.example.hrms.seed.repository.LeaveSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository repo;

    /** If username is already an employeeId, just return it. Replace with your real mapping if needed. */
    public String resolveEmployeeId(String usernameOrEmail) {
        return usernameOrEmail;
    }

    /* ============================ Employee ============================ */

    public Page<LeaveRequest> getMinePage(String employeeId, Pageable pageable) {
        return repo.findByForEmployeeIdOrderByCreatedAtDesc(employeeId, pageable);
    }

    public List<LeaveRequest> getMy(String employeeId) {
        return getMinePage(employeeId, PageRequest.of(0, 200)).getContent();
    }

    @Transactional
    public LeaveRequest applySelf(String empId, ApplyLeaveRequest req) {
        validateWindow(empId, req.fromDate(), req.toDate());
        var lr = buildNew(empId, empId, RequestSource.EMPLOYEE, req);
        return repo.save(lr);
    }

    @Transactional
    public LeaveRequest cancel(Long id, String requesterEmpId) {
        var lr = getById(id);
        if (!Objects.equals(lr.getForEmployeeId(), requesterEmpId)) {
            throw new IllegalStateException("Not allowed to cancel others' leave");
        }
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only pending leaves can be cancelled");
        }
        lr.setStatus(LeaveStatus.CANCELLED);
        return repo.save(lr);
    }

    /* ============================ HR/Admin ============================ */

    @Transactional
    public LeaveRequest applyOnBehalf(String hrEmpId, String targetEmpId, ApplyLeaveRequest req) {
        validateWindow(targetEmpId, req.fromDate(), req.toDate());
        var lr = buildNew(targetEmpId, hrEmpId, RequestSource.HR, req);
        return repo.save(lr);
    }

    public Page<LeaveRequest> searchForHr(LeaveQuery q, Pageable pageable) {
        // Spring Data 3.5+: avoid deprecated where(); use allOf/conjunction
        @SuppressWarnings("unchecked")
        Specification<LeaveRequest> spec = Specification.allOf(
                Stream.<Specification<LeaveRequest>>of(
                        LeaveSpecifications.byEmployeeIfPresent(q.employeeId()),
                        LeaveSpecifications.status(q.status()),
                        LeaveSpecifications.type(q.type()),
                        LeaveSpecifications.dateOverlaps(q.from(), q.to())
                ).filter(Objects::nonNull).toArray(Specification[]::new)
        );

        Sort sort = pageable.getSort().isUnsorted()
                ? Sort.by(Sort.Direction.DESC, "createdAt")
                : pageable.getSort();

        return repo.findAll(spec, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort));
    }

    @Transactional
    public LeaveRequest approve(Long id, String approverEmpId, String remark) {
        var lr = getById(id);
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only pending leaves can be approved");
        }
        lr.setStatus(LeaveStatus.APPROVED);
        // lr.setApproverId(approverEmpId);
        // lr.setApproverRemark(remark);
        // lr.setApprovedAt(Instant.now());
        return repo.save(lr);
    }

    @Transactional
    public LeaveRequest reject(Long id, String approverEmpId, String remark) {
        var lr = getById(id);
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalStateException("Only pending leaves can be rejected");
        }
        lr.setStatus(LeaveStatus.REJECTED);
        // lr.setApproverId(approverEmpId);
        // lr.setApproverRemark(remark);
        return repo.save(lr);
    }

    /* ============================ Common ============================ */

    public LeaveRequest getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Leave not found"));
    }

    private LeaveRequest buildNew(String forEmpId, String requestedById, RequestSource role, ApplyLeaveRequest req) {
        int days = Math.toIntExact(ChronoUnit.DAYS.between(req.fromDate(), req.toDate()) + 1);
        if (days <= 0) throw new IllegalArgumentException("Invalid date range");
        return LeaveRequest.builder()
                .forEmployeeId(forEmpId)
                .requestedById(requestedById)
                .requestedByRole(role)
                .type(req.type())
                .status(LeaveStatus.PENDING)
                .fromDate(req.fromDate())
                .toDate(req.toDate())
                .days(days)
                .reason(req.reason())
                .build();
    }

    private void validateWindow(String forEmpId, LocalDate from, LocalDate to) {
        if (from == null || to == null)
            throw new IllegalArgumentException("Dates required");
        if (to.isBefore(from))
            throw new IllegalArgumentException("toDate cannot be before fromDate");

        boolean exists = repo.existsByForEmployeeIdAndStatusInAndFromDateLessThanEqualAndToDateGreaterThanEqual(
                forEmpId,
                List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                to, from
        );
        if (exists)
            throw new IllegalStateException("Overlapping leave exists for employee");
    }

    /* ============================ Mapper ============================ */

    public static LeaveResponse toDto(LeaveRequest e) {
        return new LeaveResponse(
                e.getId(),
                e.getForEmployeeId(),
                e.getRequestedById(),
                e.getRequestedByRole().name(),
                e.getType(),
                e.getStatus(),
                e.getFromDate(),
                e.getToDate(),
                e.getDays(),
                e.getReason(),
                e.getCreatedAt()
        );
    }
}
