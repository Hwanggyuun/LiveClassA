package com.liveclassassignment.domain.auth.dto;

import com.liveclassassignment.domain.auth.entity.AuthRole;

public record LoginResponse(
        Long memberId,
        AuthRole role,
        String name,
        String email,
        String tokenType,
        String accessToken
) {
}
