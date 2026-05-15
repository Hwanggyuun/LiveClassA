package com.liveclassassignment.domain.classmate.dto;

import com.liveclassassignment.domain.classmate.entity.Classmate;

public record ClassmateResponse(
        Long id,
        String name,
        String email
) {

    public static ClassmateResponse from(Classmate classmate) {
        return new ClassmateResponse(
                classmate.getId(),
                classmate.getName(),
                classmate.getEmail()
        );
    }
}
