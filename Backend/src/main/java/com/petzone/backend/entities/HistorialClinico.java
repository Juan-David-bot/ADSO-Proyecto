package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "historial_clinico")
@Getter
@Setter
@NoArgsConstructor
public class HistorialClinico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_cita",
        nullable = false,
        unique = true
    )
    private CitaVeterinaria cita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empleado", nullable = false)
    private Empleado empleado;

    @Column(name = "peso", nullable = false,
            precision = 6, scale = 2)
    private BigDecimal peso;

    @Column(name = "valoracion", nullable = false,
            columnDefinition = "TEXT")
    private String valoracion;

    @Column(name = "diagnostico", nullable = false,
            columnDefinition = "TEXT")
    private String diagnostico;

    @Column(name = "tratamiento", nullable = false,
            columnDefinition = "TEXT")
    private String tratamiento;

    @Column(name = "recomendaciones", nullable = false,
            columnDefinition = "TEXT")
    private String recomendaciones;

    @Column(name = "proximo_control")
    private LocalDate proximoControl;

    @Column(name = "fecha_atencion",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime fechaAtencion;

}