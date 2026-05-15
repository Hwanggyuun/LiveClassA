package com.liveclassassignment.domain.classes.service;

import com.liveclassassignment.common.dto.CursorPageResponse;
import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.classes.dto.ClassEnrollmentResponse;
import com.liveclassassignment.domain.enrollment.repository.EnrollmentRepository;
import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import com.liveclassassignment.domain.classes.entity.LiveClass;
import com.liveclassassignment.domain.classes.repository.ClassRepository;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import com.liveclassassignment.domain.classes.dto.CreateClassRequest;
import com.liveclassassignment.domain.classes.dto.ClassDetailResponse;
import com.liveclassassignment.domain.classes.dto.ClassResponse;
import com.liveclassassignment.domain.creater.entity.Creater;
import com.liveclassassignment.domain.creater.repository.CreaterRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ClassRepository classRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CreaterRepository createrRepository;

    @Transactional
    public ClassResponse create(CreateClassRequest request, Long createrId) {
        Creater creater = createrRepository.findById(createrId)
                .orElseThrow(() -> new CustomException(ErrorCode.CREATER_NOT_FOUND));
        LiveClass liveClass = new LiveClass(
                creater,
                request.title(),
                request.description(),
                request.price(),
                request.capacity(),
                request.enrollmentStartDate(),
                request.enrollmentEndDate()
        );

        return ClassResponse.from(classRepository.save(liveClass));
    }

    public List<ClassResponse> findAll(ClassStatus status) {
        List<LiveClass> classes = status == null
                ? classRepository.findAll()
                : classRepository.findAllByStatus(status);

        return classes.stream()
                .map(ClassResponse::from)
                .toList();
    }

    public ClassDetailResponse findDetail(Long classId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASS_NOT_FOUND));
        long currentEnrollmentCount = enrollmentRepository.countByLiveClass_IdAndStatusNot(
                classId,
                EnrollmentStatus.CANCELLED
        );

        return ClassDetailResponse.from(liveClass, currentEnrollmentCount);
    }

    public CursorPageResponse<ClassEnrollmentResponse> findEnrollments(
            Long classId,
            Long createrId,
            Long cursorId,
            int size
    ) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASS_NOT_FOUND));
        validateOwner(liveClass, createrId);

        int requestSize = normalizeSize(size);
        List<Enrollment> enrollments = cursorId == null
                ? enrollmentRepository.findByLiveClass_IdOrderByIdDesc(classId, PageRequest.of(0, requestSize + 1))
                : enrollmentRepository.findByLiveClass_IdAndIdLessThanOrderByIdDesc(
                        classId,
                        cursorId,
                        PageRequest.of(0, requestSize + 1)
                );

        boolean hasNext = enrollments.size() > requestSize;
        List<ClassEnrollmentResponse> items = enrollments.stream()
                .limit(requestSize)
                .map(ClassEnrollmentResponse::from)
                .toList();

        Long nextCursorId = hasNext ? items.get(items.size() - 1).enrollmentId() : null;
        return new CursorPageResponse<>(items, nextCursorId, hasNext);
    }

    @Transactional
    public ClassResponse open(Long classId, Long createrId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASS_NOT_FOUND));
        validateOwner(liveClass, createrId);
        liveClass.open();
        return ClassResponse.from(liveClass);
    }

    @Transactional
    public ClassResponse close(Long classId, Long createrId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASS_NOT_FOUND));
        validateOwner(liveClass, createrId);
        liveClass.close();
        return ClassResponse.from(liveClass);
    }

    private void validateOwner(LiveClass liveClass, Long createrId) {
        if (!liveClass.getCreater().getId().equals(createrId)) {
            throw new CustomException(ErrorCode.CLASS_CREATER_FORBIDDEN);
        }
    }

    private int normalizeSize(int size) {
        if (size < 1) {
            return 20;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
