package com.ib.smurf_desk_2.service;

import com.ib.smurf_desk_2.db.entity.Department;
import com.ib.smurf_desk_2.db.entity.DepartmentCreation;
import com.ib.smurf_desk_2.db.repository.DepartmentCreationRepository;
import com.ib.smurf_desk_2.db.repository.DepartmentRepository;
import com.ib.smurf_desk_2.db.repository.SmurfRepository;
import com.ib.smurf_desk_2.department.DepartmentResponse;
import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import com.ib.smurf_desk_2.mapper.DepartmentMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class DepartmentService {
    private final DepartmentRepository departments;
    private final SmurfRepository smurfs;
    private final DepartmentCreationRepository creations;
    private final DepartmentMapper mapper;
    private final TransactionTemplate transactions;

    public DepartmentService(DepartmentRepository departments, SmurfRepository smurfs,
                             DepartmentCreationRepository creations, DepartmentMapper mapper,
                             PlatformTransactionManager transactionManager) {
        this.departments = departments;
        this.smurfs = smurfs;
        this.creations = creations;
        this.mapper = mapper;
        this.transactions = new TransactionTemplate(transactionManager);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> list() {
        return departments.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse get(UUID id) {
        return mapper.toResponse(find(id));
    }

    public DepartmentResponse create(SaveDepartmentRequest request, String idempotencyKey) {

        try {
            return transactions.execute(status -> {
                if (idempotencyKey != null) {
                    var existing = creations.findById(idempotencyKey);
                    if (existing.isPresent()) {
                        return replay(existing.get(), request);
                    }
                }
                Department department = new Department();
                mapper.updateEntity(request, department);
                departments.saveAndFlush(department);
                if (idempotencyKey != null) {
                    creations.saveAndFlush(new DepartmentCreation(idempotencyKey, department.getId(),
                        department.getName(), department.getDescription()));
                }
                return mapper.toResponse(department);
            });
        } catch (DataIntegrityViolationException ex) {
            if (idempotencyKey != null) {
                var existing = creations.findById(idempotencyKey);
                if (existing.isPresent()) {
                    return replay(existing.get(), request);
                }
            }
            if (departments.existsByName(request.getName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Отдел с таким названием уже существует", ex);
            }
            throw ex;
        }
    }

    public DepartmentResponse update(UUID id, SaveDepartmentRequest request) {
        try {
            return transactions.execute(status -> {
                Department department = find(id);
                mapper.updateEntity(request, department);
                return mapper.toResponse(departments.saveAndFlush(department));
            });
        } catch (DataIntegrityViolationException ex) {
            if (departments.existsByName(request.getName())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Отдел с таким названием уже существует", ex);
            }
            throw ex;
        }
    }

    @Transactional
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

    private DepartmentResponse replay(DepartmentCreation creation, SaveDepartmentRequest request) {
        if (!Objects.equals(creation.getName(), request.getName())
            || !Objects.equals(creation.getDescription(), request.getDescription())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ключ идемпотентности уже использован для другого запроса");
        }
        return new DepartmentResponse(creation.getDepartmentId(), creation.getName(), creation.getDescription());
    }
}
