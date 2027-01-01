package com.n4marco.aoraexambackend.feature.school.service;

import com.n4marco.aoraexambackend.common.exception.ResourceNotFoundException;
import com.n4marco.aoraexambackend.feature.school.dto.SchoolProfileResponse;
import com.n4marco.aoraexambackend.feature.school.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchoolProfileService {

    private final SchoolRepository schools;

    public SchoolProfileResponse getBySlug(String slug) {
        return schools.findBySlug(slug)
                .map(SchoolProfileResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("SCHOOL_NOT_FOUND", "Không tìm thấy trường."));
    }
}
