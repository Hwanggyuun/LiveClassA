package com.liveclassassignment.domain.enrollment.service;

import com.liveclassassignment.common.exception.CustomException;
import com.liveclassassignment.common.exception.ErrorCode;
import com.liveclassassignment.domain.classmate.entity.Classmate;
import com.liveclassassignment.domain.classmate.repository.ClassmateRepository;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentApplyResponse;
import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.repository.EnrollmentRepository;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import com.liveclassassignment.domain.classes.entity.LiveClass;
import com.liveclassassignment.domain.classes.repository.ClassRepository;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import com.liveclassassignment.infrastructure.lock.RedisLockManager;
import com.liveclassassignment.domain.enrollment.dto.EnrollmentResponse;
import com.liveclassassignment.domain.waitlist.dto.WaitlistResponse;
import com.liveclassassignment.domain.waitlist.service.WaitlistService;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {

    private final ClassRepository classRepository;
    private final ClassmateRepository classmateRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final RedisLockManager redisLockManager;
    private final TransactionTemplate transactionTemplate;
    private final WaitlistService waitlistService;

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EnrollmentApplyResponse enroll(Long classId, Long classmateId) {
        String lockKey = "class:%d:enroll".formatted(classId);
        return redisLockManager.executeWithLock(
                lockKey,
                Duration.ofSeconds(3),
                Duration.ofSeconds(10),
                () -> transactionTemplate.execute(status -> enrollWithLock(classId, classmateId))
        );
    }

    private EnrollmentApplyResponse enrollWithLock(Long classId, Long classmateId) {
        LiveClass liveClass = classRepository.findById(classId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASS_NOT_FOUND));
        Classmate classmate = classmateRepository.findById(classmateId)
                .orElseThrow(() -> new CustomException(ErrorCode.CLASSMATE_NOT_FOUND));

        if (liveClass.getStatus() != ClassStatus.OPEN) {
            throw new CustomException(ErrorCode.CLASS_NOT_OPEN);
        }

        long currentEnrollmentCount = enrollmentRepository.countByLiveClass_IdAndStatusNot(
                classId,
                EnrollmentStatus.CANCELLED
        );
        if (currentEnrollmentCount >= liveClass.getCapacity()) {
            WaitlistResponse waitlist = waitlistService.join(classId, classmateId);
            return EnrollmentApplyResponse.waitlisted(waitlist);
        }

        EnrollmentResponse enrollment = EnrollmentResponse.from(enrollmentRepository.save(new Enrollment(liveClass, classmate)));
        return EnrollmentApplyResponse.enrolled(enrollment);
    }

    @Transactional
    public EnrollmentResponse confirmEnrollment(Long enrollmentId, Long classmateId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENROLLMENT_NOT_FOUND));
        validateOwner(enrollment, classmateId);
        enrollment.confirmEnrollment();
        return EnrollmentResponse.from(enrollment);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EnrollmentResponse cancel(Long enrollmentId, Long classmateId) {
        Long classId = enrollmentRepository.findLiveClassIdById(enrollmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENROLLMENT_NOT_FOUND));
        String lockKey = "class:%d:enroll".formatted(classId);
        return redisLockManager.executeWithLock(
                lockKey,
                Duration.ofSeconds(3),
                Duration.ofSeconds(10),
                () -> transactionTemplate.execute(status -> cancelWithLock(enrollmentId, classmateId))
        );
    }

    private EnrollmentResponse cancelWithLock(Long enrollmentId, Long classmateId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new CustomException(ErrorCode.ENROLLMENT_NOT_FOUND));
        validateOwner(enrollment, classmateId);
        enrollment.cancel();
        EnrollmentResponse response = EnrollmentResponse.from(enrollment);

        promoteNextWaitlist(enrollment.getLiveClass());

        return response;
    }

    private void promoteNextWaitlist(LiveClass liveClass) {
        Optional<Long> nextClassmateId = waitlistService.popNextClassmateId(liveClass.getId());
        if (nextClassmateId.isEmpty()) {
            return;
        }

        Classmate nextClassmate = classmateRepository.findById(nextClassmateId.get())
                .orElseThrow(() -> new CustomException(ErrorCode.CLASSMATE_NOT_FOUND));
        enrollmentRepository.save(new Enrollment(liveClass, nextClassmate));
    }

    private void validateOwner(Enrollment enrollment, Long classmateId) {
        if (!enrollment.getClassmate().getId().equals(classmateId)) {
            throw new CustomException(ErrorCode.ENROLLMENT_FORBIDDEN);
        }
    }
}
