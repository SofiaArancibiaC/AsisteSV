package com.js.smartvolt.asiste_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Datos de apoyo para la recuperacion de contrasena.
 * Tabla: recupera_usuario.
 */
@Entity
@Table(name = "recupera_usuario")
@Getter
@Setter
@NoArgsConstructor
public class RecuperarUsuario {

    @Id
    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "codigo", length = 50)
    private String codigo;
}
