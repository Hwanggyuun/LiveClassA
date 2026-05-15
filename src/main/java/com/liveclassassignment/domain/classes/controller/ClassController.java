package com.liveclassassignment.domain.classes.controller;

import com.liveclassassignment.common.dto.CursorPageResponse;
import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.classes.dto.ClassEnrollmentResponse;
import com.liveclassassignment.domain.classes.dto.CreateClassRequest;
import com.liveclassassignment.domain.classes.dto.ClassDetailResponse;
import com.liveclassassignment.domain.classes.dto.ClassResponse;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import com.liveclassassignment.domain.classes.service.ClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static com.liveclassassignment.config.SwaggerConfig.BEARER_AUTH;

@RestController
@RequiredArgsConstructor
@RequestMapping("/classes")
@Tag(name = "Classes", description = "강의 관리 API")
public class ClassController {

    private final ClassService classService;
    private final AuthService authService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "강의 등록", description = "강사 토큰으로 강의를 등록합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public ClassResponse create(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody CreateClassRequest request
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.create(request, creater.memberId());
    }

    @GetMapping
    @Operation(summary = "강의 목록 조회", description = "상태 필터로 강의 목록을 조회합니다.")
    public List<ClassResponse> findAll(@RequestParam(required = false) ClassStatus status) {
        return classService.findAll(status);
    }

    @GetMapping("/{classId}")
    @Operation(summary = "강의 상세 조회", description = "현재 신청 인원을 포함한 강의 상세를 조회합니다.")
    public ClassDetailResponse findDetail(@PathVariable Long classId) {
        return classService.findDetail(classId);
    }

    @GetMapping("/{classId}/enrollments")
    @Operation(summary = "강의별 수강생 목록 조회", description = "강사가 본인 강의의 신청 목록을 cursor 방식으로 조회합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public CursorPageResponse<ClassEnrollmentResponse> findEnrollments(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId,
            @RequestParam(required = false) Long cursorId,
            @RequestParam(defaultValue = "20") int size
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.findEnrollments(classId, creater.memberId(), cursorId, size);
    }

    @PatchMapping("/{classId}/open")
    @Operation(summary = "강의 모집 시작", description = "강사가 본인 강의를 OPEN 상태로 변경합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public ClassResponse open(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.open(classId, creater.memberId());
    }

    @PatchMapping("/{classId}/close")
    @Operation(summary = "강의 모집 마감", description = "강사가 본인 강의를 CLOSED 상태로 변경합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public ClassResponse close(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.close(classId, creater.memberId());
    }
}
