package com.liveclassassignment.domain.auth.service;

import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.auth.dto.AuthMember;
import com.liveclassassignment.domain.auth.dto.LoginRequest;
import com.liveclassassignment.domain.auth.dto.LoginResponse;
import com.liveclassassignment.domain.auth.entity.AuthRole;
import com.liveclassassignment.domain.classmate.entity.Classmate;
import com.liveclassassignment.domain.classmate.repository.ClassmateRepository;
import com.liveclassassignment.domain.creater.entity.Creater;
import com.liveclassassignment.domain.creater.repository.CreaterRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final ClassmateRepository classmateRepository;
    private final CreaterRepository createrRepository;
    private final BearerTokenProvider bearerTokenProvider;

    public LoginResponse login(LoginRequest request) {
        Optional<Classmate> classmate = classmateRepository.findByEmail(request.email());
        Optional<Creater> creater = createrRepository.findByEmail(request.email());

        if (classmate.isPresent() && creater.isPresent()) {
            throw new CustomException(ErrorCode.AUTH_EMAIL_DUPLICATED);
        }
        if (classmate.isPresent()) {
            return loginClassmate(classmate.get());
        }
        if (creater.isPresent()) {
            return loginCreater(creater.get());
        }

        throw new CustomException(ErrorCode.AUTH_MEMBER_NOT_FOUND);
    }

    public AuthMember requireClassmate(String authorizationHeader) {
        AuthMember member = bearerTokenProvider.parse(authorizationHeader);
        if (member.role() != AuthRole.CLASSMATE) {
            throw new CustomException(ErrorCode.AUTH_CLASSMATE_REQUIRED);
        }
        return member;
    }

    public AuthMember requireCreater(String authorizationHeader) {
        AuthMember member = bearerTokenProvider.parse(authorizationHeader);
        if (member.role() != AuthRole.CREATER) {
            throw new CustomException(ErrorCode.AUTH_CREATER_REQUIRED);
        }
        return member;
    }

    private LoginResponse loginClassmate(Classmate classmate) {
        AuthMember member = new AuthMember(classmate.getId(), classmate.getRole(), classmate.getEmail());
        return new LoginResponse(
                classmate.getId(),
                classmate.getRole(),
                classmate.getName(),
                classmate.getEmail(),
                "Bearer",
                bearerTokenProvider.createToken(member)
        );
    }

    private LoginResponse loginCreater(Creater creater) {
        AuthMember member = new AuthMember(creater.getId(), creater.getRole(), creater.getEmail());
        return new LoginResponse(
                creater.getId(),
                creater.getRole(),
                creater.getName(),
                creater.getEmail(),
                "Bearer",
                bearerTokenProvider.createToken(member)
        );
    }
}
