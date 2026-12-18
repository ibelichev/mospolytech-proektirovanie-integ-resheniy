package com.ib.smurf_desk_2.mapper;

import com.ib.smurf_desk_2.db.entity.Department;
import com.ib.smurf_desk_2.department.DepartmentResponse;
import com.ib.smurf_desk_2.department.SaveDepartmentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    DepartmentResponse toResponse(Department department);

    @Mapping(target = "id", ignore = true)
    void updateEntity(SaveDepartmentRequest request, @MappingTarget Department department);
}
