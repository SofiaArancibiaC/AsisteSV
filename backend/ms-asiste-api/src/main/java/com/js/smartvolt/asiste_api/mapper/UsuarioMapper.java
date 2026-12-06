package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.UsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.UsuarioResponse;
import com.js.smartvolt.asiste_api.model.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioMapper INSTANCE = Mappers.getMapper(UsuarioMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "faena", ignore = true)
    Usuario requestToEntity(UsuarioRequest request);

    @Mapping(target = "faenaId", source = "faena.id")
    UsuarioResponse entityToResponse(Usuario entity);
}
