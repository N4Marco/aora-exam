package com.n4marco.aoraexambackend.feature.school.controller;

import com.n4marco.aoraexambackend.feature.school.dto.SchoolProfileResponse;
import com.n4marco.aoraexambackend.feature.school.service.SchoolProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/schools/{schoolSlug}")
@Tag(name = "Trường học", description = "Thông tin công khai của trường")
public class SchoolProfileController {

    private final SchoolProfileService profiles;

    @GetMapping("/profile")
    @Operation(summary = "Lấy hồ sơ công khai của trường")
    public SchoolProfileResponse getProfile(
            @Parameter(example = "truong-demo")
            @PathVariable
            @Size(max = 100, message = "Slug trường không được vượt quá 100 ký tự")
            @Pattern(regexp = "[a-z0-9]+(-[a-z0-9]+)*", message = "Slug trường không đúng định dạng")
            String schoolSlug
    ) {
        return profiles.getBySlug(schoolSlug);
    }
}
