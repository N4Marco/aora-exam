package com.n4marco.aoraexambackend.feature.school.dto;

import com.n4marco.aoraexambackend.feature.school.entity.School;
import io.swagger.v3.oas.annotations.media.Schema;

public record SchoolProfileResponse(
        @Schema(description = "Tên hiển thị của trường", example = "Trường THPT Demo") String name,
        @Schema(description = "URL logo công khai, nếu đã có", nullable = true) String logoUrl,
        @Schema(description = "Thông báo trên trang trường", nullable = true) String announcement) {

    public static SchoolProfileResponse from(School school) {
        return new SchoolProfileResponse(school.getName(), null, school.getAnnouncement());
    }
}
