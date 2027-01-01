package com.n4marco.aoraexambackend.feature.school.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "schools")
public class School {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String slug;

    @Getter
    @Column(nullable = false)
    private String name;

    @Getter
    @Column(columnDefinition = "text")
    private String announcement;
}
