package com.js.smartvolt.asiste_api.dto.request;

import com.js.smartvolt.asiste_api.model.Rol;

public record UsuarioRequest(
    String correo,
    String nombre,
    String passwordHash,
    String codigo,
    Rol rol,
    Long faenaId,
    Boolean activo,
    String preguntaSeguridad,
    String respuestaSeguridadHash
) {
}
