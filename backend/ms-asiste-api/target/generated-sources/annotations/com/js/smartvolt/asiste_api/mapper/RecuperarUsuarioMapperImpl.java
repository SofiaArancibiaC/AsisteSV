package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.RecuperarUsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.RecuperarUsuarioResponse;
import com.js.smartvolt.asiste_api.model.RecuperarUsuario;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T16:50:39-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class RecuperarUsuarioMapperImpl implements RecuperarUsuarioMapper {

    @Override
    public RecuperarUsuario requestToEntity(RecuperarUsuarioRequest request) {
        if ( request == null ) {
            return null;
        }

        RecuperarUsuario recuperarUsuario = new RecuperarUsuario();

        recuperarUsuario.setCorreo( request.correo() );
        recuperarUsuario.setNombre( request.nombre() );
        recuperarUsuario.setPasswordHash( request.passwordHash() );
        recuperarUsuario.setCodigo( request.codigo() );

        return recuperarUsuario;
    }

    @Override
    public RecuperarUsuarioResponse entityToResponse(RecuperarUsuario entity) {
        if ( entity == null ) {
            return null;
        }

        String correo = null;
        String nombre = null;
        String codigo = null;

        correo = entity.getCorreo();
        nombre = entity.getNombre();
        codigo = entity.getCodigo();

        RecuperarUsuarioResponse recuperarUsuarioResponse = new RecuperarUsuarioResponse( correo, nombre, codigo );

        return recuperarUsuarioResponse;
    }
}
