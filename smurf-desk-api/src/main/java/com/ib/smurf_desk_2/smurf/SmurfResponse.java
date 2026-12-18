package com.ib.smurf_desk_2.smurf;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmurfResponse {
    private UUID id;

    private String name;

    private String personnelNumber;

    private String login;

    private LocalDate dateOfHire;

    private Integer rating;

    private UUID departmentId;

    private String profession;
}
