package com.petzone.backend.entities;

import java.math.BigDecimal;

import jakarta.persistence.*;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.ModalidadServicio;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "servicios_veterinarios")
@Getter
@Setter
@NoArgsConstructor
public class ServicioVeterinario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio")
    private Integer idServicio;

    @Column(name = "nombre", nullable = false,
            unique = true, length = 120)
    private String nombre;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "modalidad", nullable = false)
    private ModalidadServicio modalidad;

    @Column(name = "precio", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoRegistro estado = EstadoRegistro.activo;

}