package com.liveclassassignment.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "COMMON_001", "Invalid request."),
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "COMMON_002", "Validation failed."),

    AUTH_TOKEN_REQUIRED(HttpStatus.UNAUTHORIZED, "AUTH_001", "Bearer token is required."),
    AUTH_TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "AUTH_002", "Invalid bearer token."),
    AUTH_MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "AUTH_003", "Member not found."),
    AUTH_EMAIL_DUPLICATED(HttpStatus.CONFLICT, "AUTH_004", "Duplicated email exists."),
    AUTH_CLASSMATE_REQUIRED(HttpStatus.FORBIDDEN, "AUTH_005", "Classmate role is required."),
    AUTH_CREATER_REQUIRED(HttpStatus.FORBIDDEN, "AUTH_006", "Creater role is required."),

    CLASS_NOT_FOUND(HttpStatus.NOT_FOUND, "CLASS_001", "Class not found."),
    CLASS_NOT_OPEN(HttpStatus.BAD_REQUEST, "CLASS_002", "Class is not open for enrollment."),
    CLASS_CREATER_FORBIDDEN(HttpStatus.FORBIDDEN, "CLASS_003", "Only the class creater can change class status."),

    CLASSMATE_NOT_FOUND(HttpStatus.NOT_FOUND, "CLASSMATE_001", "Classmate not found."),
    CLASSMATE_FORBIDDEN(HttpStatus.FORBIDDEN, "CLASSMATE_002", "Only own enrollments can be viewed."),

    CREATER_NOT_FOUND(HttpStatus.NOT_FOUND, "CREATER_001", "Creater not found."),

    ENROLLMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "ENROLLMENT_001", "Enrollment not found."),
    ENROLLMENT_FORBIDDEN(HttpStatus.FORBIDDEN, "ENROLLMENT_002", "Only the enrollment classmate can change enrollment status."),
    ENROLLMENT_CANCEL_PERIOD_EXPIRED(HttpStatus.BAD_REQUEST, "ENROLLMENT_003", "Enrollment can only be cancelled within 7 days."),

    WAITLIST_NOT_FOUND(HttpStatus.NOT_FOUND, "WAITLIST_001", "Classmate is not in waitlist."),

    LOCK_ACQUIRE_FAILED(HttpStatus.CONFLICT, "LOCK_001", "Failed to acquire distributed lock."),
    LOCK_INTERRUPTED(HttpStatus.INTERNAL_SERVER_ERROR, "LOCK_002", "Interrupted while waiting for distributed lock.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }
}
