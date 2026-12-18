package com.ib.smurf_desk_2.controller;

import com.ib.smurf_desk_2.department.*;
import com.ib.smurf_desk_2.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.hibernate.service.spi.InjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments")
@AllArgsConstructor
public class DepartmentController {

    private final DepartmentService service;

    @GetMapping
    @Operation(summary = "Список отделов")
    public List<DepartmentResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить отдел")
    public DepartmentResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @Operation(summary = "Создать отдел")
    public ResponseEntity<DepartmentResponse> create(
        @Valid @RequestBody SaveDepartmentRequest request,
        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        DepartmentResponse response = service.create(request, idempotencyKey);
        return ResponseEntity.created(URI.create("/api/v1/departments/" + response.getId())).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Заменить данные отдела")
    public DepartmentResponse update(@PathVariable UUID id, @Valid @RequestBody SaveDepartmentRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить отдел")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
