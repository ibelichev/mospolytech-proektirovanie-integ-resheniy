package com.ib.smurf_desk_2.db.repository;

import com.ib.smurf_desk_2.db.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    boolean existsByName(String name);
}
