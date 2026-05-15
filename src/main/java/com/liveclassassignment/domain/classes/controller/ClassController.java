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

@RestController
@RequiredArgsConstructor
@RequestMapping("/classes")
public class ClassController {

    private final ClassService classService;
    private final AuthService authService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClassResponse create(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody CreateClassRequest request
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.create(request, creater.memberId());
    }

    @GetMapping
    public List<ClassResponse> findAll(@RequestParam(required = false) ClassStatus status) {
        return classService.findAll(status);
    }

    @GetMapping("/{classId}")
    public ClassDetailResponse findDetail(@PathVariable Long classId) {
        return classService.findDetail(classId);
    }

    @GetMapping("/{classId}/enrollments")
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
    public ClassResponse open(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.open(classId, creater.memberId());
    }

    @PatchMapping("/{classId}/close")
    public ClassResponse close(
            @RequestHeader("Authorization") String authorizationHeader,
            @PathVariable Long classId
    ) {
        AuthMember creater = authService.requireCreater(authorizationHeader);
        return classService.close(classId, creater.memberId());
    }
}
