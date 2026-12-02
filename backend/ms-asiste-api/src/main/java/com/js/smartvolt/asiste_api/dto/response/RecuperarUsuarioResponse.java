package com.js.smartvolt.asiste_api.dto.response;

public record RecuperarUsuarioResponse(
    String correo,
    String nombre,
    String codigo
) {
}
