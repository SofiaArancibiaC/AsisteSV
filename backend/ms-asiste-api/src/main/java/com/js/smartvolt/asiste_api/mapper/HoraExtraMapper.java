package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.HoraExtraRequest;
import com.js.smartvolt.asiste_api.dto.response.HoraExtraResponse;
import com.js.smartvolt.asiste_api.model.HoraExtra;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface HoraExtraMapper {

    HoraExtraMapper INSTANCE = Mappers.getMapper(HoraExtraMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", ignore = true)
    HoraExtra requestToEntity(HoraExtraRequest request);

    HoraExtraResponse entityToResponse(HoraExtra entity);
}
