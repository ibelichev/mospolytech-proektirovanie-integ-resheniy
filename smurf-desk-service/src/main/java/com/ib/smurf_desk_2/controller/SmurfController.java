package com.ib.smurf_desk_2.controller;

import com.ib.smurf_desk_2.smurf.*;
import com.ib.smurf_desk_2.service.SmurfService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/smurfs")
public class SmurfController {
    private final SmurfService service;

    public SmurfController(SmurfService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Список смурфиков")
    public List<SmurfResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить смурфика")
    public SmurfResponse get(@PathVariable UUID id) {
        return service.get(id);
    }

    @PostMapping
    @Operation(summary = "Создать смурфика")
    public ResponseEntity<SmurfResponse> create(@Valid @RequestBody SaveSmurfRequest request) {
        SmurfResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/smurfs/" + response.getId())).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Заменить данные смурфика")
    public SmurfResponse update(@PathVariable UUID id, @Valid @RequestBody SaveSmurfRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить смурфика")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
