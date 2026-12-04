package com.petzone.backend.entities;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "historial_citas")
@Getter
@Setter
@NoArgsConstructor
public class HistorialCita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cita", nullable = false)
    private CitaVeterinaria cita;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "estado_anterior", length = 40)
    private String estadoAnterior;

    @Column(name = "estado_nuevo", nullable = false,
            length = 40)
    private String estadoNuevo;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "fecha",
            insertable = false, updatable = false)
    private LocalDateTime fecha;

}