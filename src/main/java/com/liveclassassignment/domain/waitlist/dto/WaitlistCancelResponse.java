package com.liveclassassignment.domain.waitlist.dto;

public record WaitlistCancelResponse(
        Long classId,
        Long classmateId,
        boolean cancelled
) {
}
