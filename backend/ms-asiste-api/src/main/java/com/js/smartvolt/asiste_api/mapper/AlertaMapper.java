package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.AlertaRequest;
import com.js.smartvolt.asiste_api.dto.response.AlertaResponse;
import com.js.smartvolt.asiste_api.model.Alerta;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface AlertaMapper {

    AlertaMapper INSTANCE = Mappers.getMapper(AlertaMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "faena", ignore = true)
    @Mapping(target = "asistencia", ignore = true)
    Alerta requestToEntity(AlertaRequest request);

    AlertaResponse entityToResponse(Alerta entity);
}
