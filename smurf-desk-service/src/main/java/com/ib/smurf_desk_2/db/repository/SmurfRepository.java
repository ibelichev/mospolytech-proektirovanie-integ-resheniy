package com.ib.smurf_desk_2.db.repository;

import com.ib.smurf_desk_2.db.entity.Smurf;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface SmurfRepository extends JpaRepository<Smurf, UUID> {
    boolean existsByDepartmentId(UUID departmentId);
    List<Smurf> findByDepartmentIdAndProfessionIgnoreCase(UUID departmentId, String profession);
}
