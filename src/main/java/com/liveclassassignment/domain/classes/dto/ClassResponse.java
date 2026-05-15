package com.liveclassassignment.domain.classes.dto;

import com.liveclassassignment.domain.classes.entity.LiveClass;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ClassResponse(
        Long id,
        Long createrId,
        String title,
        String description,
        BigDecimal price,
        int capacity,
        LocalDate enrollmentStartDate,
        LocalDate enrollmentEndDate,
        ClassStatus status
) {

    public static ClassResponse from(LiveClass liveClass) {
        return new ClassResponse(
                liveClass.getId(),
                liveClass.getCreater().getId(),
                liveClass.getTitle(),
                liveClass.getDescription(),
                liveClass.getPrice(),
                liveClass.getCapacity(),
                liveClass.getEnrollmentStartDate(),
                liveClass.getEnrollmentEndDate(),
                liveClass.getStatus()
        );
    }
}
