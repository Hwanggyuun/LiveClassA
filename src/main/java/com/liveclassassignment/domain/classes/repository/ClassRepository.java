package com.liveclassassignment.domain.classes.repository;

import com.liveclassassignment.domain.classes.entity.LiveClass;
import com.liveclassassignment.domain.classes.entity.ClassStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassRepository extends JpaRepository<LiveClass, Long> {

    List<LiveClass> findAllByStatus(ClassStatus status);
}
