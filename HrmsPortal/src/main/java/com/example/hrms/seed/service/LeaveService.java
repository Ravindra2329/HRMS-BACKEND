// src/main/java/com/example/hrms/leaves/LeaveService.java
package com.example.hrms.seed.service;


import com.example.hrms.seed.dto.leave.LeaveRequestCreateRequest;
import com.example.hrms.seed.dto.leave.LeaveRequestDto;
import com.example.hrms.seed.dto.leave.PageResponse;
import com.example.hrms.seed.model.leave.LeaveRequest;
import com.example.hrms.seed.model.leave.LeaveStatus;
import com.example.hrms.seed.model.leave.LeaveType;
import com.example.hrms.seed.repository.LeaveRequestRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository repo;

    public PageResponse<LeaveRequestDto> listByEmployee(String employeeId, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 500));
        Page<LeaveRequest> p = repo.findByEmployeeIdOrderByCreatedAtDesc(employeeId, pageable);
        List<LeaveRequestDto> items = p.getContent().stream().map(this::toDto).toList();
        return new PageResponse<>(items, p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    @Transactional
    public LeaveRequestDto createForEmployee(String employeeId, LeaveRequestCreateRequest req) {
        LocalDate start = req.startDate();
        LocalDate end = (req.endDate() != null) ? req.endDate() : req.startDate();
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("\"endDate\" cannot be before \"startDate\"");
        }

        // Optional: block overlaps for PENDING/APPROVED
        List<LeaveRequest> overlaps = repo.findByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                employeeId,
                List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED, LeaveStatus.SUBMITTED),
                end, start
        );
        if (!overlaps.isEmpty()) {
            throw new IllegalStateException("Overlapping leave exists in PENDING/APPROVED/SUBMITTED state");
        }

        LeaveRequest entity = LeaveRequest.builder()
                .employeeId(employeeId)
                .type(LeaveType.fromClient(req.type()))
                .startDate(start)
                .endDate(end)
                .days((int) (end.toEpochDay() - start.toEpochDay()) + 1)
                .reason(req.reason().trim())
                .status(LeaveStatus.PENDING)
                .build();

        return toDto(repo.save(entity));
    }

    private LeaveRequestDto toDto(LeaveRequest e) {
        return new LeaveRequestDto(
                e.getId(),
                e.getEmployeeId(),
                e.getType().name(),          // your UI already title-cases if needed
                e.getStartDate(),
                e.getEndDate(),
                e.getDays(),
                e.getReason(),
                e.getStatus().name().toLowerCase(), // UI expects lower for color mapping
                e.getApproverName(),
                e.getCreatedAt()
        );
    }
}
