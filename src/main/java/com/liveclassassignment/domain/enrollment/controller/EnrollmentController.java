package com.liveclassassignment.domain.enrollment.controller;

import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentApplyResponse;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import com.liveclassassignment.domain.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/enrollment")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final AuthService authService;

    @PostMapping("/classes/{classId}")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentApplyResponse enroll(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.enroll(classId, classmate.memberId());
    }

    @PatchMapping("/{enrollmentId}/confirm")
    public EnrollmentResponse confirmEnrollment(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long enrollmentId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.confirmEnrollment(enrollmentId, classmate.memberId());
    }

    @PatchMapping("/{enrollmentId}/cancel")
    public EnrollmentResponse cancel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long enrollmentId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.cancel(enrollmentId, classmate.memberId());
    }
}
