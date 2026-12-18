package com.ib.smurf_desk_2.service;

import com.ib.smurf_desk_2.db.entity.Department;
import com.ib.smurf_desk_2.db.repository.DepartmentRepository;
import com.ib.smurf_desk_2.db.repository.SmurfRepository;
import com.ib.smurf_desk_2.department.DepartmentResponse;
import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import com.ib.smurf_desk_2.mapper.DepartmentMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository departments;
    private final SmurfRepository smurfs;
    private final DepartmentMapper mapper;

    public DepartmentService(DepartmentRepository departments, SmurfRepository smurfs, DepartmentMapper mapper) {
        this.departments = departments;
        this.smurfs = smurfs;
        this.mapper = mapper;
    }

    public List<DepartmentResponse> list() {
        return departments.findAll().stream().map(mapper::toResponse).toList();
    }

    public DepartmentResponse get(UUID id) {
        return mapper.toResponse(find(id));
    }

    public DepartmentResponse create(SaveDepartmentRequest request) {
        Department department = new Department();
        mapper.updateEntity(request, department);
        departments.saveAndFlush(department);
        return mapper.toResponse(department);
    }

    public DepartmentResponse update(UUID id, SaveDepartmentRequest request) {
        Department department = find(id);
        mapper.updateEntity(request, department);
        return mapper.toResponse(departments.save(department));
    }

    public void delete(UUID id) {
        Department department = find(id);
        if (smurfs.existsByDepartmentId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "В отделе есть смурфики");
        }
        departments.delete(department);
    }

    private Department find(UUID id) {
        return departments.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отдел не найден"));
    }
}
