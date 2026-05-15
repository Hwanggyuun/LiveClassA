package com.liveclassassignment.domain.enrollment.dto;

import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        Long classId,
        Long classmateId,
        EnrollmentStatus status,
        LocalDateTime requestedAt,
        LocalDateTime confirmedAt,
        LocalDateTime cancelledAt
) {

    public static EnrollmentResponse from(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getLiveClass().getId(),
                enrollment.getClassmate().getId(),
                enrollment.getStatus(),
                enrollment.getRequestedAt(),
                enrollment.getConfirmedAt(),
                enrollment.getCancelledAt()
        );
    }
}
