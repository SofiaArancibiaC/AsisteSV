package com.js.smartvolt.asiste_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Solicitud de horas extra de un usuario.
 * Tabla: hora_extra.
 */
@Entity
@Table(name = "hora_extra")
@Getter
@Setter
@NoArgsConstructor
public class HoraExtra {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "hora_extra_seq")
    @SequenceGenerator(name = "hora_extra_seq", sequenceName = "hora_extra_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "horas", nullable = false)
    private Double horas;

    @Column(name = "motivo", nullable = false, length = 255)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoHorasExtras estado;

    @Column(name = "nota", nullable = false, length = 500)
    private String nota = "";
}
