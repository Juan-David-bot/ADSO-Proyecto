package com.petzone.backend.entities;

import java.time.LocalDateTime;

import com.petzone.backend.enums.EstadoRegistro;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "permisos")
@Getter
@Setter
@NoArgsConstructor
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_permiso")
    private Integer idPermiso;

    @Column(name = "codigo", nullable = false,
            unique = true, length = 100)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "modulo", nullable = false, length = 60)
    private String modulo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoRegistro estado = EstadoRegistro.activo;

    @Column(name = "fecha_registro", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}