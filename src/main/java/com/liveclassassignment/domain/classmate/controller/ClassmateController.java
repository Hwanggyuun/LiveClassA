package com.liveclassassignment.domain.classmate.controller;

import com.liveclassassignment.common.dto.CursorPageResponse;
import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.classmate.dto.ClassmateResponse;
import com.liveclassassignment.domain.classmate.dto.CreateClassmateRequest;
import com.liveclassassignment.domain.classmate.service.ClassmateService;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static com.liveclassassignment.config.SwaggerConfig.BEARER_AUTH;

@RestController
@RequiredArgsConstructor
@RequestMapping("/classmates")
@Tag(name = "Classmates", description = "수강생 API")
public class ClassmateController {

    private final ClassmateService classmateService;
    private final AuthService authService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "수강생 생성", description = "수강생을 생성합니다.")
    public ClassmateResponse create(@Valid @RequestBody CreateClassmateRequest request) {
        return classmateService.create(request);
    }

    @GetMapping("/{classmateId}/enrollments")
    @Operation(summary = "내 수강 신청 목록 조회", description = "수강생 본인의 신청 내역을 cursor 방식으로 조회합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public CursorPageResponse<EnrollmentResponse> findEnrollments(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classmateId,
            @RequestParam(required = false) Long cursorId,
            @RequestParam(defaultValue = "20") int size
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        if (!classmate.memberId().equals(classmateId)) {
            throw new CustomException(ErrorCode.CLASSMATE_FORBIDDEN);
        }
        return classmateService.findEnrollments(classmateId, cursorId, size);
    }
}
