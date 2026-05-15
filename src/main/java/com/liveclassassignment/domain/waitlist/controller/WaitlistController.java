package com.liveclassassignment.domain.waitlist.controller;

import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.waitlist.dto.WaitlistCancelResponse;
import com.liveclassassignment.domain.waitlist.dto.WaitlistResponse;
import com.liveclassassignment.domain.waitlist.service.WaitlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static com.liveclassassignment.config.SwaggerConfig.BEARER_AUTH;

@RestController
@RequiredArgsConstructor
@RequestMapping("/waitlist")
@Tag(name = "Waitlist", description = "Redis ZSET 기반 대기열 API")
public class WaitlistController {

    private final WaitlistService waitlistService;
    private final AuthService authService;

    @PostMapping("/classes/{classId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "대기열 등록", description = "수강생을 강의 대기열에 등록합니다. Redis ZSET으로 순서를 관리합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public WaitlistResponse join(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.join(classId, classmate.memberId());
    }

    @GetMapping("/classes/{classId}/me")
    @Operation(summary = "내 대기 번호 조회", description = "수강생 본인의 대기 번호를 조회합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public WaitlistResponse getMyWaitlist(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.getMyWaitlist(classId, classmate.memberId());
    }

    @DeleteMapping("/classes/{classId}/me")
    @Operation(summary = "대기열 취소", description = "수강생 본인을 강의 대기열에서 제거합니다.", security = @SecurityRequirement(name = BEARER_AUTH))
    public WaitlistCancelResponse cancel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.cancel(classId, classmate.memberId());
    }
}
