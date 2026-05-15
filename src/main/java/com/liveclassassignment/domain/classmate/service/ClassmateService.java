package com.liveclassassignment.domain.classmate.service;

import com.liveclassassignment.common.dto.CursorPageResponse;
import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.classmate.dto.ClassmateResponse;
import com.liveclassassignment.domain.classmate.dto.CreateClassmateRequest;
import com.liveclassassignment.domain.classmate.entity.Classmate;
import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.classmate.repository.ClassmateRepository;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import com.liveclassassignment.domain.enrollment.repository.EnrollmentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassmateService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ClassmateRepository classmateRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public ClassmateResponse create(CreateClassmateRequest request) {
        Classmate classmate = new Classmate(request.name(), request.email());
        return ClassmateResponse.from(classmateRepository.save(classmate));
    }

    public CursorPageResponse<EnrollmentResponse> findEnrollments(Long classmateId, Long cursorId, int size) {
        if (!classmateRepository.existsById(classmateId)) {
            throw new CustomException(ErrorCode.CLASSMATE_NOT_FOUND);
        }

        int requestSize = normalizeSize(size);
        List<Enrollment> enrollments = cursorId == null
                ? enrollmentRepository.findByClassmate_IdOrderByIdDesc(classmateId, PageRequest.of(0, requestSize + 1))
                : enrollmentRepository.findByClassmate_IdAndIdLessThanOrderByIdDesc(
                        classmateId,
                        cursorId,
                        PageRequest.of(0, requestSize + 1)
                );

        boolean hasNext = enrollments.size() > requestSize;
        List<EnrollmentResponse> items = enrollments.stream()
                .limit(requestSize)
                .map(EnrollmentResponse::from)
                .toList();

        Long nextCursorId = hasNext ? items.get(items.size() - 1).id() : null;
        return new CursorPageResponse<>(items, nextCursorId, hasNext);
    }

    private int normalizeSize(int size) {
        if (size < 1) {
            return 20;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
