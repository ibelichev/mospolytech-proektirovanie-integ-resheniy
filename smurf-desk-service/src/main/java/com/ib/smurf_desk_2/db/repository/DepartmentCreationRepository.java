package com.ib.smurf_desk_2.db.repository;

import com.ib.smurf_desk_2.db.entity.DepartmentCreation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentCreationRepository extends JpaRepository<DepartmentCreation, String> {
}
