package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.FaenaRequest;
import com.js.smartvolt.asiste_api.dto.response.FaenaResponse;
import com.js.smartvolt.asiste_api.model.Faena;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface FaenaMapper {

    FaenaMapper INSTANCE = Mappers.getMapper(FaenaMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "presentes", ignore = true)
    @Mapping(target = "total", ignore = true)
    Faena requestToEntity(FaenaRequest request);

    FaenaResponse entityToResponse(Faena entity);
}
