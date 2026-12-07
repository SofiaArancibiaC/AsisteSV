package com.js.smartvolt.asiste_api.mapper;

import com.js.smartvolt.asiste_api.dto.request.UsuarioRequest;
import com.js.smartvolt.asiste_api.dto.response.UsuarioResponse;
import com.js.smartvolt.asiste_api.model.Faena;
import com.js.smartvolt.asiste_api.model.Rol;
import com.js.smartvolt.asiste_api.model.Usuario;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-12-07T03:14:00-0300",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 25.0.3 (JetBrains s.r.o.)"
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

        Long faenaId = null;
        Long id = null;
        String correo = null;
        String nombre = null;
        String codigo = null;
        Rol rol = null;
        Boolean activo = null;
        String preguntaSeguridad = null;

        faenaId = entityFaenaId( entity );
        id = entity.getId();
        correo = entity.getCorreo();
        nombre = entity.getNombre();
        codigo = entity.getCodigo();
        rol = entity.getRol();
        activo = entity.getActivo();
        preguntaSeguridad = entity.getPreguntaSeguridad();

        UsuarioResponse usuarioResponse = new UsuarioResponse( id, correo, nombre, codigo, rol, faenaId, activo, preguntaSeguridad );

        return usuarioResponse;
    }

    private Long entityFaenaId(Usuario usuario) {
        if ( usuario == null ) {
            return null;
        }
        Faena faena = usuario.getFaena();
        if ( faena == null ) {
            return null;
        }
        Long id = faena.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
