package com.liveclassassignment.domain.classmate.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateClassmateRequest(
        @NotBlank String name,
        @NotBlank @Email String email
) {
}
