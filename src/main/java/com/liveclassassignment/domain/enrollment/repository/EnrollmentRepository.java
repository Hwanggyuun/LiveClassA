package com.liveclassassignment.domain.enrollment.repository;

import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    long countByLiveClass_IdAndStatusNot(Long classId, EnrollmentStatus status);

    List<Enrollment> findByClassmate_IdOrderByIdDesc(Long classmateId, Pageable pageable);

    List<Enrollment> findByClassmate_IdAndIdLessThanOrderByIdDesc(Long classmateId, Long cursorId, Pageable pageable);

    List<Enrollment> findByLiveClass_IdOrderByIdDesc(Long classId, Pageable pageable);

    List<Enrollment> findByLiveClass_IdAndIdLessThanOrderByIdDesc(Long classId, Long cursorId, Pageable pageable);
}
