package com.n4marco.aoraexambackend.feature.school.service;

import com.n4marco.aoraexambackend.common.exception.ResourceNotFoundException;
import com.n4marco.aoraexambackend.feature.school.dto.SchoolProfileResponse;
import com.n4marco.aoraexambackend.feature.school.entity.School;
import com.n4marco.aoraexambackend.feature.school.repository.SchoolRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SchoolProfileServiceTest {

    private final SchoolRepository schools = mock(SchoolRepository.class);
    private final SchoolProfileService service = new SchoolProfileService(schools);

    @Test
    @DisplayName("Ánh xạ trường tìm được thành hồ sơ công khai")
    void returnsProfileOfSchoolFoundBySlug() {
        var school = mock(School.class);
        when(school.getName()).thenReturn("Trường THPT Demo");
        when(school.getAnnouncement()).thenReturn("Chào mừng đến với Aora Exam");
        when(schools.findBySlug("truong-demo")).thenReturn(Optional.of(school));

        assertEquals(
                new SchoolProfileResponse("Trường THPT Demo", null, "Chào mừng đến với Aora Exam"),
                service.getBySlug("truong-demo")
        );
    }

    @Test
    @DisplayName("Báo không tìm thấy trường khi slug không tồn tại")
    void throwsSchoolNotFoundWhenSlugDoesNotExist() {
        when(schools.findBySlug("truong-khong-ton-tai")).thenReturn(Optional.empty());

        var error = assertThrows(ResourceNotFoundException.class,
                () -> service.getBySlug("truong-khong-ton-tai"));

        assertEquals("SCHOOL_NOT_FOUND", error.getCode());
    }
}
