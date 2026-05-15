package com.liveclassassignment.domain.enrollment.repository;

import com.liveclassassignment.domain.enrollment.entity.Enrollment;
import com.liveclassassignment.domain.enrollment.entity.EnrollmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    long countByLiveClass_IdAndStatusNot(Long classId, EnrollmentStatus status);

    List<Enrollment> findAllByClassmate_Id(Long classmateId);

    List<Enrollment> findAllByLiveClass_Id(Long classId);
}
