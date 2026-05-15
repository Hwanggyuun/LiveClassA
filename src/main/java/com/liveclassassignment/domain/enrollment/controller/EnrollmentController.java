package com.liveclassassignment.domain.enrollment.controller;

import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentApplyResponse;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import com.liveclassassignment.domain.enrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static com.liveclassassignment.config.SwaggerConfig.BEARER_AUTH;

@RestController
@RequiredArgsConstructor
@RequestMapping("/enrollment")
@Tag(name = "Enrollment", description = "수강 신청 API")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final AuthService authService;

    @PostMapping("/classes/{classId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "수강 신청", description = "수강생 토큰으로 강의에 신청합니다. 정원이 가득 찬 경우 대기열에 자동 등록됩니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public EnrollmentApplyResponse enroll(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.enroll(classId, classmate.memberId());
    }

    @PatchMapping("/{enrollmentId}/confirm")
    @Operation(summary = "수강 신청 확정", description = "수강생 본인의 신청을 CONFIRMED 상태로 변경합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public EnrollmentResponse confirmEnrollment(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long enrollmentId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.confirmEnrollment(enrollmentId, classmate.memberId());
    }

    @PatchMapping("/{enrollmentId}/cancel")
    @Operation(summary = "수강 취소", description = "수강생 본인의 신청을 7일 이내에 취소합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public EnrollmentResponse cancel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long enrollmentId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return enrollmentService.cancel(enrollmentId, classmate.memberId());
    }
}
