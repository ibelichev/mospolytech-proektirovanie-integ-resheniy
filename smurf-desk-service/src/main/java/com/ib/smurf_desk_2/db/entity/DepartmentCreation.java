package com.ib.smurf_desk_2.db.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
public class DepartmentCreation {
    @Id
    @Column(length = 255)
    private String idempotencyKey;

    @Column(nullable = false)
    private UUID departmentId;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    public DepartmentCreation(String idempotencyKey, UUID departmentId, String name, String description) {
        this.idempotencyKey = idempotencyKey;
        this.departmentId = departmentId;
        this.name = name;
        this.description = description;
    }
}
