package com.liveclassassignment.domain.creater.service;

import com.liveclassassignment.domain.creater.dto.CreateCreaterRequest;
import com.liveclassassignment.domain.creater.dto.CreaterResponse;
import com.liveclassassignment.domain.creater.entity.Creater;
import com.liveclassassignment.domain.creater.repository.CreaterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CreaterService {

    private final CreaterRepository createrRepository;

    @Transactional
    public CreaterResponse create(CreateCreaterRequest request) {
        Creater creater = new Creater(request.name(), request.email());
        return CreaterResponse.from(createrRepository.save(creater));
    }

    public List<CreaterResponse> findAll() {
        return createrRepository.findAll().stream()
                .map(CreaterResponse::from)
                .toList();
    }
}
