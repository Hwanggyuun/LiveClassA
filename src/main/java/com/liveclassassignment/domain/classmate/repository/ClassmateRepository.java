package com.liveclassassignment.domain.classmate.repository;

import com.liveclassassignment.domain.classmate.entity.Classmate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassmateRepository extends JpaRepository<Classmate, Long> {

    Optional<Classmate> findByEmail(String email);
}
