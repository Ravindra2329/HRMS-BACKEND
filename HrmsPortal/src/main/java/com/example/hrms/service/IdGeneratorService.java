package com.example.hrms.service;

import com.example.hrms.model.IdCounter;
import com.example.hrms.repository.IdCounterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class IdGeneratorService {

    private final IdCounterRepository counters;

    private static final DateTimeFormatter SEG_FMT = DateTimeFormatter.ofPattern("MMddyy");
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    @Transactional
    public String nextEmployeeId() {
        String segment = ZonedDateTime.now(ZONE).format(SEG_FMT);
        IdCounter row = counters.findById(segment)
                .orElseGet(() -> IdCounter.builder().segment(segment).value(0).build());
        int next = (row.getValue() == null ? 0 : row.getValue()) + 1;
        row.setValue(next);
        counters.save(row);
        return "CT-" + segment + String.format("%03d", next);
    }

    @Transactional(readOnly = true)
    public String peekNextEmployeeId() {
        String segment = ZonedDateTime.now(ZONE).format(SEG_FMT);
        return counters.findById(segment)
                .map(c -> "CT-" + segment + String.format("%03d", (c.getValue() == null ? 0 : c.getValue()) + 1))
                .orElse("CT-" + segment + "001");
    }
}
