package com.n4marco.aoraexambackend.feature.school.controller;

import com.jayway.jsonpath.JsonPath;
import com.n4marco.aoraexambackend.feature.school.entity.School;
import com.n4marco.aoraexambackend.feature.school.repository.SchoolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers
@ActiveProfiles("local")
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.flyway.locations=classpath:db/migration"
)
class SchoolProfileControllerIntegrationTest {

    private static final UUID DEMO_SCHOOL_ID = UUID.fromString("3c710690-7e7a-4f5f-a587-298528faaffd");

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    @LocalServerPort
    private int port;

    @Autowired
    private SchoolRepository schools;

    @BeforeEach
    void seedDemoSchool() {
        schools.deleteAllInBatch();

        var school = BeanUtils.instantiateClass(School.class);
        ReflectionTestUtils.setField(school, "id", DEMO_SCHOOL_ID);
        ReflectionTestUtils.setField(school, "slug", "truong-demo");
        ReflectionTestUtils.setField(school, "name", "Trường THPT Demo");
        ReflectionTestUtils.setField(school, "announcement", "Chào mừng thầy cô và học sinh đến với Aora Exam.");
        schools.saveAndFlush(school);
    }

    @Test
    @DisplayName("Trả hồ sơ trường công khai khi chưa đăng nhập")
    void returnsPublicDemoSchoolProfileWithoutAuthentication() throws IOException, InterruptedException {
        var response = getSchoolProfile("truong-demo");

        assertEquals(200, response.statusCode());
        var profile = JsonPath.parse(response.body());
        assertEquals("Trường THPT Demo", profile.read("$.name", String.class));
        assertNull(profile.read("$.logoUrl", String.class));
        assertEquals("Chào mừng thầy cô và học sinh đến với Aora Exam.",
                profile.read("$.announcement", String.class));
    }

    @Test
    @DisplayName("Trả 404 khi không tìm thấy trường")
    void returnsNotFoundForAnUnknownSchoolSlug() throws IOException, InterruptedException {
        var response = getSchoolProfile("truong-khong-ton-tai");

        assertEquals(404, response.statusCode());
        var error = JsonPath.parse(response.body());
        assertEquals("SCHOOL_NOT_FOUND", error.read("$.errorCode", String.class));
        assertEquals(404, error.read("$.status", Integer.class));
        assertEquals("/api/v1/schools/truong-khong-ton-tai/profile", error.read("$.path", String.class));
        assertNotNull(Instant.parse(error.read("$.timestamp", String.class)));
        assertFalse(error.read("$", Map.class).containsKey("errors"));
    }

    @Test
    @DisplayName("Trả 400 khi slug sai định dạng")
    void returnsBadRequestForAnInvalidSchoolSlug() throws IOException, InterruptedException {
        var response = getSchoolProfile("TRUONG_DEMO");

        assertEquals(400, response.statusCode());
        var error = JsonPath.parse(response.body());
        assertEquals("VALIDATION_FAILED", error.read("$.errorCode", String.class));
        assertEquals("Slug trường không đúng định dạng", error.read("$.errors.schoolSlug", String.class));
    }

    private HttpResponse<String> getSchoolProfile(String slug) throws IOException, InterruptedException {
        return get("/api/v1/schools/" + slug + "/profile");
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        var uri = URI.create("http://localhost:" + port + path);
        try (var client = HttpClient.newHttpClient()) {
            return client.send(HttpRequest.newBuilder(uri).GET().build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
