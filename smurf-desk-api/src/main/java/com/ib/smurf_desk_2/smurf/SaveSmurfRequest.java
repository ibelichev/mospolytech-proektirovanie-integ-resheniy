package com.ib.smurf_desk_2.smurf;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

@Schema(description = "Данные для создания или полной замены смурфика")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SaveSmurfRequest {
    @NotBlank
    @Size(max = 255)
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank
    @Size(max = 255)
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String login;

    @NotNull
    @Schema(example = "2024-01-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate dateOfHire;

    private Integer rating;

    @Schema(description = "ID отдела; null, если отдел не назначен")
    private UUID departmentId;

    @Size(max = 255)
    @Schema(description = "Профессия смурфика", example = "Инженер")
    private String profession;

    public SaveSmurfRequest(String name, String login, LocalDate dateOfHire, Integer rating, UUID departmentId) {
        this(name, login, dateOfHire, rating, departmentId, null);
    }
}
