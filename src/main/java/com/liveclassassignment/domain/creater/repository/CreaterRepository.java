package com.liveclassassignment.domain.creater.repository;

import com.liveclassassignment.domain.creater.entity.Creater;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreaterRepository extends JpaRepository<Creater, Long> {

    Optional<Creater> findByEmail(String email);
}
