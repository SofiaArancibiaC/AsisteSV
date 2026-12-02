package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.TurnoRequest;
import com.js.smartvolt.asiste_api.dto.response.TurnoResponse;
import com.js.smartvolt.asiste_api.model.Turno;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TurnoMapper {

    TurnoMapper INSTANCE = Mappers.getMapper(TurnoMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    Turno requestToEntity(TurnoRequest request);

    TurnoResponse entityToResponse(Turno entity);
}
