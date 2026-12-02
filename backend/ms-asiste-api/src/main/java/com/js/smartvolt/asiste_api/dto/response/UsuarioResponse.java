package com.js.smartvolt.asiste_api.dto.response;

import com.js.smartvolt.asiste_api.model.Rol;

public record UsuarioResponse(
    Long id,
    String correo,
    String nombre,
    String codigo,
    Rol rol,
    Long faenaId,
    Boolean activo,
    String preguntaSeguridad
) {
}
