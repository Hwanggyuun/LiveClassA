package com.liveclassassignment.domain.auth.service;

import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.entity.AuthRole;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class BearerTokenProvider {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String TOKEN_DELIMITER = ":";

    public String createToken(AuthMember member) {
        String payload = String.join(
                TOKEN_DELIMITER,
                member.role().name(),
                member.memberId().toString(),
                member.email()
        );
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
    }

    public AuthMember parse(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            throw new CustomException(ErrorCode.AUTH_TOKEN_REQUIRED);
        }

        try {
            String token = authorizationHeader.substring(BEARER_PREFIX.length());
            String payload = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = payload.split(TOKEN_DELIMITER, 3);
            if (parts.length != 3) {
                throw new CustomException(ErrorCode.AUTH_TOKEN_INVALID);
            }

            return new AuthMember(
                    Long.valueOf(parts[1]),
                    AuthRole.valueOf(parts[0]),
                    parts[2]
            );
        } catch (IllegalArgumentException e) {
            throw new CustomException(ErrorCode.AUTH_TOKEN_INVALID, e);
        }
    }
}
