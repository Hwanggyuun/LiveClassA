package com.liveclassassignment.domain.auth.dto;

import com.liveclassassignment.domain.auth.entity.AuthRole;

public record AuthMember(
        Long memberId,
        AuthRole role,
        String email
) {
}
