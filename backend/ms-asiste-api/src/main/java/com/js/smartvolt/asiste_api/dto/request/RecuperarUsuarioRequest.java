package com.js.smartvolt.asiste_api.dto.request;

public record RecuperarUsuarioRequest(
    String correo,
    String nombre,
    String passwordHash,
    String codigo
) {
}
