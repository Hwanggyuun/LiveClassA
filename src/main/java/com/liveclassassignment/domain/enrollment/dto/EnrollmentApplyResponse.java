package com.liveclassassignment.domain.enrollment.dto;

import com.liveclassassignment.domain.waitlist.dto.WaitlistResponse;

public record EnrollmentApplyResponse(
        EnrollmentApplyStatus status,
        EnrollmentResponse enrollment,
        WaitlistResponse waitlist
) {

    public static EnrollmentApplyResponse enrolled(EnrollmentResponse enrollment) {
        return new EnrollmentApplyResponse(EnrollmentApplyStatus.ENROLLED, enrollment, null);
    }

    public static EnrollmentApplyResponse waitlisted(WaitlistResponse waitlist) {
        return new EnrollmentApplyResponse(EnrollmentApplyStatus.WAITLISTED, null, waitlist);
    }
}
