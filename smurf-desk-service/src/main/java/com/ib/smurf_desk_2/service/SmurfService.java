package com.ib.smurf_desk_2.service;
import com.ib.smurf_desk_2.db.entity.Smurf;
import com.ib.smurf_desk_2.db.repository.DepartmentRepository;
import com.ib.smurf_desk_2.db.repository.SmurfRepository;
import com.ib.smurf_desk_2.smurf.*;
import org.springframework.stereotype.Service;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class SmurfService {
    private final SmurfRepository smurfs;
    private final DepartmentRepository departments;
    public SmurfService(SmurfRepository smurfs, DepartmentRepository departments) {
        this.smurfs = smurfs;
        this.departments = departments;
    }
    public List<SmurfResponse> list() {
        return smurfs.findAll().stream().map(this::response).toList();
    }
    public SmurfResponse get(UUID id) {
        return response(find(id));
    }
    public SmurfResponse create(SaveSmurfRequest request) {
        Smurf smurf = new Smurf();
        apply(smurf, request); smurfs.saveAndFlush(smurf);
        return response(smurf);
    }
    public SmurfResponse update(UUID id, SaveSmurfRequest request) {
        Smurf smurf = find(id);
        apply(smurf, request);
        return response(smurfs.save(smurf));
    }
    public void delete(UUID id) {
        smurfs.delete(find(id));
    }
    private Smurf find(UUID id) {
        return smurfs.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Смурфик не найден"));
    }
    private void apply(Smurf smurf, SaveSmurfRequest request) {
        smurf.setName(request.getName());
        smurf.setLogin(request.getLogin());
        smurf.setDateOfHire(request.getDateOfHire());
        smurf.setRating(request.getRating());
        smurf.setDepartment(request.getDepartmentId() == null ? null : departments.findById(request.getDepartmentId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Отдел не найден")));
    }
    private SmurfResponse response(Smurf s) {
        return new SmurfResponse(s.getId(), s.getName(), s.getPersonnelNumber(), s.getLogin(), s.getDateOfHire(),
            s.getRating(), s.getDepartment() == null ? null : s.getDepartment().getId());
    }
}
