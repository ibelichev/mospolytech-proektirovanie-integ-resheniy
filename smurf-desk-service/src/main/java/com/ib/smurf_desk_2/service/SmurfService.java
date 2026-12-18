package com.ib.smurf_desk_2.service;

import com.ib.smurf_desk_2.db.entity.Smurf;
import com.ib.smurf_desk_2.db.repository.DepartmentRepository;
import com.ib.smurf_desk_2.db.repository.SmurfRepository;
import com.ib.smurf_desk_2.mapper.SmurfMapper;
import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import com.ib.smurf_desk_2.smurf.SmurfResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SmurfService {
    private final SmurfRepository smurfs;
    private final DepartmentRepository departments;
    private final SmurfMapper mapper;

    public SmurfService(SmurfRepository smurfs, DepartmentRepository departments, SmurfMapper mapper) {
        this.smurfs = smurfs;
        this.departments = departments;
        this.mapper = mapper;
    }

    public List<SmurfResponse> list() {
        return smurfs.findAll().stream().map(mapper::toResponse).toList();
    }

    public List<SmurfResponse> listByDepartmentAndProfession(UUID departmentId, String profession) {
        if (!departments.existsById(departmentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Отдел не найден");
        }
        if (profession == null || profession.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите профессию");
        }
        return smurfs.findByDepartmentIdAndProfessionIgnoreCase(departmentId, profession.trim())
            .stream().map(mapper::toResponse).toList();
    }

    public SmurfResponse get(UUID id) {
        return mapper.toResponse(find(id));
    }

    public SmurfResponse create(SaveSmurfRequest request) {
        Smurf smurf = new Smurf();
        smurf.setLogin("smurf-" + UUID.randomUUID());
        smurf.setRating(0);
        apply(smurf, request);
        smurfs.saveAndFlush(smurf);
        return mapper.toResponse(smurf);
    }

    public SmurfResponse update(UUID id, SaveSmurfRequest request) {
        Smurf smurf = find(id);
        apply(smurf, request);
        return mapper.toResponse(smurfs.save(smurf));
    }

    public void delete(UUID id) {
        smurfs.delete(find(id));
    }

    private Smurf find(UUID id) {
        return smurfs.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Смурфик не найден"));
    }

    private void apply(Smurf smurf, SaveSmurfRequest request) {
        mapper.updateEntity(request, smurf);
        smurf.setDepartment(request.getDepartmentId() == null ? null : departments.findById(request.getDepartmentId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отдел не найден")));
    }
}
