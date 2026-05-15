package com.liveclassassignment.domain.classes.dto;

import com.liveclassassignment.domain.classes.entity.LiveClass;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ClassDetailResponse(
        Long id,
        Long createrId,
        String title,
        String description,
        BigDecimal price,
        int capacity,
        long currentEnrollmentCount,
        LocalDate enrollmentStartDate,
        LocalDate enrollmentEndDate,
        ClassStatus status
) {

    public static ClassDetailResponse from(LiveClass liveClass, long currentEnrollmentCount) {
        return new ClassDetailResponse(
                liveClass.getId(),
                liveClass.getCreater().getId(),
                liveClass.getTitle(),
                liveClass.getDescription(),
                liveClass.getPrice(),
                liveClass.getCapacity(),
                currentEnrollmentCount,
                liveClass.getEnrollmentStartDate(),
                liveClass.getEnrollmentEndDate(),
                liveClass.getStatus()
        );
    }
}
