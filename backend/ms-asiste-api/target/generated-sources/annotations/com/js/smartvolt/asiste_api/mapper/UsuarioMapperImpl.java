package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.UsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.UsuarioResponse;
import com.js.smartvolt.asiste_api.model.Rol;
import com.js.smartvolt.asiste_api.model.Usuario;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-02T16:50:39-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class UsuarioMapperImpl implements UsuarioMapper {

    @Override
    public Usuario requestToEntity(UsuarioRequest request) {
        if ( request == null ) {
            return null;
        }

        Usuario usuario = new Usuario();

        usuario.setCorreo( request.correo() );
        usuario.setNombre( request.nombre() );
        usuario.setPasswordHash( request.passwordHash() );
        usuario.setCodigo( request.codigo() );
        usuario.setRol( request.rol() );
        usuario.setActivo( request.activo() );
        usuario.setPreguntaSeguridad( request.preguntaSeguridad() );
        usuario.setRespuestaSeguridadHash( request.respuestaSeguridadHash() );

        return usuario;
    }

    @Override
    public UsuarioResponse entityToResponse(Usuario entity) {
        if ( entity == null ) {
            return null;
        }

        Long id = null;
        String correo = null;
        String nombre = null;
        String codigo = null;
        Rol rol = null;
        Boolean activo = null;
        String preguntaSeguridad = null;

        id = entity.getId();
        correo = entity.getCorreo();
        nombre = entity.getNombre();
        codigo = entity.getCodigo();
        rol = entity.getRol();
        activo = entity.getActivo();
        preguntaSeguridad = entity.getPreguntaSeguridad();

        Long faenaId = null;

        UsuarioResponse usuarioResponse = new UsuarioResponse( id, correo, nombre, codigo, rol, faenaId, activo, preguntaSeguridad );

        return usuarioResponse;
    }
}
