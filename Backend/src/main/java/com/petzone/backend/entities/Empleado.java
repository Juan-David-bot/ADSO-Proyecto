package com.petzone.backend.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.petzone.backend.enums.TipoDocumentoEmpleado;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "empleados",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_empleado_documento",
            columnNames = {
                "tipo_documento",
                "numero_documento"
            }
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empleado")
    private Integer idEmpleado;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_usuario",
        nullable = false,
        unique = true
    )
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false)
    private TipoDocumentoEmpleado tipoDocumento;

    @Column(name = "numero_documento",
            nullable = false, length = 25)
    private String numeroDocumento;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "tarjeta_profesional",
            unique = true, length = 50)
    private String tarjetaProfesional;

    @Column(name = "especialidad", length = 120)
    private String especialidad;

    @Column(name = "fecha_contratacion")
    private LocalDate fechaContratacion;

    @Column(name = "fecha_registro", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}