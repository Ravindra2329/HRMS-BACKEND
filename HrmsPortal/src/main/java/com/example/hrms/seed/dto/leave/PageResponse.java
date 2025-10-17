// src/main/java/com/example/hrms/common/PageResponse.java
package com.example.hrms.seed.dto.leave;

import java.util.List;

public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
