package com.ib.smurf_desk_2.mapper;

import com.ib.smurf_desk_2.db.entity.Smurf;
import com.ib.smurf_desk_2.smurf.SaveSmurfRequest;
import com.ib.smurf_desk_2.smurf.SmurfResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SmurfMapper {

    @Mapping(target = "departmentId", source = "department.id")
    SmurfResponse toResponse(Smurf smurf);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "personnelNumber", ignore = true)
    @Mapping(target = "login", ignore = true)
    @Mapping(target = "rating", ignore = true)
    @Mapping(target = "department", ignore = true)
    void updateEntity(SaveSmurfRequest request, @MappingTarget Smurf smurf);
}
