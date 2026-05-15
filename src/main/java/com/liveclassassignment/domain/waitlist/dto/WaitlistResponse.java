package com.liveclassassignment.domain.waitlist.dto;

public record WaitlistResponse(
        Long classId,
        Long classmateId,
        long waitingNumber
) {
}
