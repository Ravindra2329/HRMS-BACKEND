package com.example.hrms.dto;

import com.example.hrms.model.OutboxEmail;
import lombok.Value;

import java.time.Instant;
import java.util.Map;

@Value
public class OutboxRowDto {
    Long id;
    String to;
    String subject;
    String body;
    String status;
    Instant at;
    Map<String,Object> meta;

    public static OutboxRowDto of(OutboxEmail e) {
        return new OutboxRowDto(
                e.getId(), e.getTo(), e.getSubject(), e.getBody(), e.getStatus(), e.getAt(), e.getMeta()
        );
    }
}
