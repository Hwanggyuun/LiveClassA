package com.liveclassassignment.domain.classes.service;

import com.liveclassassignment.domain.classes.dto.ClassEnrollmentResponse;
import com.liveclassassignment.domain.enrollment.repository.EnrollmentRepository;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassService {

    private final ClassRepository classRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CreaterRepository createrRepository;

    @Transactional
    public ClassResponse create(CreateClassRequest request, Long createrId) {
        Creater creater = createrRepository.findById(createrId)
                .orElseThrow(() -> new IllegalArgumentException("Creater not found: " + createrId));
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
                .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));
        long currentEnrollmentCount = enrollmentRepository.countByLiveClass_IdAndStatusNot(
                classId,
                EnrollmentStatus.CANCELLED
        );

        return ClassDetailResponse.from(liveClass, currentEnrollmentCount);
    }

    public List<ClassEnrollmentResponse> findEnrollments(Long classId, Long createrId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));
        validateOwner(liveClass, createrId);

        return enrollmentRepository.findAllByLiveClass_Id(classId).stream()
                .map(ClassEnrollmentResponse::from)
                .toList();
    }

    @Transactional
    public ClassResponse open(Long classId, Long createrId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));
        validateOwner(liveClass, createrId);
        liveClass.open();
        return ClassResponse.from(liveClass);
    }

    @Transactional
    public ClassResponse close(Long classId, Long createrId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found: " + classId));
        validateOwner(liveClass, createrId);
        liveClass.close();
        return ClassResponse.from(liveClass);
    }

    private void validateOwner(LiveClass liveClass, Long createrId) {
        if (!liveClass.getCreater().getId().equals(createrId)) {
            throw new IllegalStateException("Only the class creater can change class status.");
        }
    }
}
