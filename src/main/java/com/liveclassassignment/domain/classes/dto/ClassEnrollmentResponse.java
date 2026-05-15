package com.liveclassassignment.domain.classes.dto;

import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import java.time.LocalDateTime;

public record ClassEnrollmentResponse(
        Long enrollmentId,
        Long classmateId,
        String classmateName,
        String classmateEmail,
        EnrollmentStatus status,
        LocalDateTime requestedAt,
        LocalDateTime confirmedAt,
        LocalDateTime cancelledAt
) {

    public static ClassEnrollmentResponse from(Enrollment enrollment) {
        return new ClassEnrollmentResponse(
                enrollment.getId(),
                enrollment.getClassmate().getId(),
                enrollment.getClassmate().getName(),
                enrollment.getClassmate().getEmail(),
                enrollment.getStatus(),
                enrollment.getRequestedAt(),
                enrollment.getConfirmedAt(),
                enrollment.getCancelledAt()
        );
    }
}
