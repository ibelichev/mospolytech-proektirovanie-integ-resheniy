package com.ib.smurf_desk_2.controller;

import com.ib.smurf_desk_2.service.SmurfService;
import com.ib.smurf_desk_2.smurf.SmurfResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departments/{departmentId}/smurfs")
public class DepartmentSmurfController {
    private final SmurfService service;

    public DepartmentSmurfController(SmurfService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Получить смурфиков отдела по профессии")
    public List<SmurfResponse> listByProfession(@PathVariable UUID departmentId, @RequestParam String profession) {
        return service.listByDepartmentAndProfession(departmentId, profession);
    }
}
