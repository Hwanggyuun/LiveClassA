package com.liveclassassignment.domain.creater.controller;

import com.liveclassassignment.domain.creater.dto.CreateCreaterRequest;
import com.liveclassassignment.domain.creater.dto.CreaterResponse;
import com.liveclassassignment.domain.creater.service.CreaterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/creaters")
@Tag(name = "Creaters", description = "강사 API")
public class CreaterController {

    private final CreaterService createrService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "강사 생성", description = "강사를 생성합니다.")
    public CreaterResponse create(@Valid @RequestBody CreateCreaterRequest request) {
        return createrService.create(request);
    }
}
