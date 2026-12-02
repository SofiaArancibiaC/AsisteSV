package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.RecuperarUsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.RecuperarUsuarioResponse;
import com.js.smartvolt.asiste_api.model.RecuperarUsuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface RecuperarUsuarioMapper {

    RecuperarUsuarioMapper INSTANCE = Mappers.getMapper(RecuperarUsuarioMapper.class);

    @Mapping(target = "correo", source = "correo")
    RecuperarUsuario requestToEntity(RecuperarUsuarioRequest request);

    RecuperarUsuarioResponse entityToResponse(RecuperarUsuario entity);
}
