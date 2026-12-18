package com.ib.smurf_desk_2.service;
import com.ib.smurf_desk_2.db.entity.Department;
import com.ib.smurf_desk_2.db.repository.DepartmentRepository;
import com.ib.smurf_desk_2.db.repository.SmurfRepository;
import com.ib.smurf_desk_2.department.*;
import org.springframework.stereotype.Service;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository departments;
    private final SmurfRepository smurfs;
    public DepartmentService(DepartmentRepository departments, SmurfRepository smurfs) {
        this.departments = departments;
        this.smurfs = smurfs;
    }
    public List<DepartmentResponse> list() {
        return departments.findAll().stream().map(this::response).toList();
    }
    public DepartmentResponse get(UUID id) {
        return response(find(id));
    }
    public DepartmentResponse create(SaveDepartmentRequest request) {
        Department department = new Department();
        apply(department, request);
        departments.saveAndFlush(department);
        return response(department);
    }
    public DepartmentResponse update(UUID id, SaveDepartmentRequest request) {
        Department department = find(id);
        apply(department, request);
        return response(departments.save(department));
    }
    public void delete(UUID id) {
        Department department = find(id);
        if (smurfs.existsByDepartmentId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "В отделе есть смурфики");
        }
        departments.delete(department);
    }
    private Department find(UUID id) {
        return departments.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отдел не найден"));
    }
    private void apply(Department department, SaveDepartmentRequest request) {
        department.setName(request.getName()); department.setDescription(request.getDescription());
    }
    private DepartmentResponse response(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getDescription());
    }
}
