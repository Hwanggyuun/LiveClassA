package com.liveclassassignment.domain.waitlist.controller;

import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.service.AuthService;
import com.liveclassassignment.domain.waitlist.dto.WaitlistCancelResponse;
import com.liveclassassignment.domain.waitlist.dto.WaitlistResponse;
import com.liveclassassignment.domain.waitlist.service.WaitlistService;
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

@RestController
@RequiredArgsConstructor
@RequestMapping("/waitlist")
public class WaitlistController {

    private final WaitlistService waitlistService;
    private final AuthService authService;

    @PostMapping("/classes/{classId}")
    @ResponseStatus(HttpStatus.CREATED)
    public WaitlistResponse join(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.join(classId, classmate.memberId());
    }

    @GetMapping("/classes/{classId}/me")
    public WaitlistResponse getMyWaitlist(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.getMyWaitlist(classId, classmate.memberId());
    }

    @DeleteMapping("/classes/{classId}/me")
    public WaitlistCancelResponse cancel(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember classmate = authService.requireClassmate(authorizationHeader);
        return waitlistService.cancel(classId, classmate.memberId());
    }
}
