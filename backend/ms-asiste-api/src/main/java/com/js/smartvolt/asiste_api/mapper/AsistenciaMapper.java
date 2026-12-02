package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.AsistenciaRequest;
import com.js.smartvolt.asiste_api.dto.response.AsistenciaResponse;
import com.js.smartvolt.asiste_api.model.Asistencia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AsistenciaMapper {

    AsistenciaMapper INSTANCE = Mappers.getMapper(AsistenciaMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    Asistencia requestToEntity(AsistenciaRequest request);

    AsistenciaResponse entityToResponse(Asistencia entity);
}
