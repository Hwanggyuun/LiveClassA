package com.liveclassassignment.domain.classmate.service;

import com.liveclassassignment.domain.classmate.dto.ClassmateResponse;
import com.liveclassassignment.domain.classmate.dto.CreateClassmateRequest;
import com.liveclassassignment.domain.classmate.entity.Classmate;
import com.liveclassassignment.domain.classmate.repository.ClassmateRepository;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import com.liveclassassignment.domain.enrollment.repository.EnrollmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassmateService {

    private final ClassmateRepository classmateRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public ClassmateResponse create(CreateClassmateRequest request) {
        Classmate classmate = new Classmate(request.name(), request.email());
        return ClassmateResponse.from(classmateRepository.save(classmate));
    }

    public List<ClassmateResponse> findAll() {
        return classmateRepository.findAll().stream()
                .map(ClassmateResponse::from)
                .toList();
    }

    public List<EnrollmentResponse> findEnrollments(Long classmateId) {
        if (!classmateRepository.existsById(classmateId)) {
            throw new IllegalArgumentException("Classmate not found: " + classmateId);
        }

        return enrollmentRepository.findAllByClassmate_Id(classmateId).stream()
                .map(EnrollmentResponse::from)
                .toList();
    }
}
