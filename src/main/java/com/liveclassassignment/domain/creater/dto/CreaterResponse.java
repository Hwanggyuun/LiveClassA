package com.liveclassassignment.domain.creater.dto;

import com.liveclassassignment.domain.creater.entity.Creater;

public record CreaterResponse(
        Long id,
        String name,
        String email
) {

    public static CreaterResponse from(Creater creater) {
        return new CreaterResponse(
                creater.getId(),
                creater.getName(),
                creater.getEmail()
        );
    }
}
