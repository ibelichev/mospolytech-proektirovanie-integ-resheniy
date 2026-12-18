package com.ib.smurf_desk_2.controller;

import com.ib.smurf_desk_2.smurf.*;
import com.ib.smurf_desk_2.service.SmurfService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v3/smurfs")
@AllArgsConstructor
public class SmurfControllerV3 {
    private final SmurfService service;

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
}
