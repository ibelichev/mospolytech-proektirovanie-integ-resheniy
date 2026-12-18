package com.ib.smurf_desk_2.db.entity;

import com.ib.smurf_desk_2.util.GeneratedPersonnelNumber;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Smurf {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @GeneratedPersonnelNumber
    @Column(nullable = false, unique = true, length = 6, updatable = false)
    private String personnelNumber;

    @Column(nullable = false)
    private String login;

    @Column(nullable = false)
    private LocalDate dateOfHire;

    private Integer rating;

    private String profession;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
}
