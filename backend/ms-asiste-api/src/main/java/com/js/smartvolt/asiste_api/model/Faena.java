package com.js.smartvolt.asiste_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lugar de trabajo donde se registra la asistencia.
 * Tabla: faena.
 */
@Entity
@Table(name = "faena")
@Getter
@Setter
@NoArgsConstructor
public class Faena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150, unique = true)
    private String nombre;

    @Column(name = "presentes", nullable = false)
    private Integer presentes = 0;

    @Column(name = "total", nullable = false)
    private Integer total = 0;

    @Column(name = "latitud", nullable = false)
    private Double latitud = 0.0;

    @Column(name = "longitud", nullable = false)
    private Double longitud = 0.0;

    @Column(name = "radio_metros", nullable = false)
    private Double radioMetros = 100.0;
}
