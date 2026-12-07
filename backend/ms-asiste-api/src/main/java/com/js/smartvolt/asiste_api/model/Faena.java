package com.js.smartvolt.asiste_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "faena_seq")
    @SequenceGenerator(name = "faena_seq", sequenceName = "faena_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150, unique = true)
    private String nombre;

    @Column(name = "frente", nullable = false, length = 150)
    private String frente = "";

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

    @Column(name = "baliza_uuid", nullable = false, length = 100)
    private String balizaUuid = "";

    @Column(name = "baliza_major")
    private Integer balizaMajor;

    @Column(name = "baliza_minor")
    private Integer balizaMinor;

    @Column(name = "baliza_rssi_min", nullable = false)
    private Integer balizaRssiMin = -75;
}
