package com.n4marco.aoraexambackend.feature.school.repository;

import com.n4marco.aoraexambackend.feature.school.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SchoolRepository extends JpaRepository<School, UUID> {

    Optional<School> findBySlug(String slug);
}
