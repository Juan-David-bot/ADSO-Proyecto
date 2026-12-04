package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.petzone.backend.enums.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "mascotas")
@Getter
@Setter
@NoArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mascota")
    private Integer idMascota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @Column(name = "nombre", nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "especie", nullable = false)
    private EspecieMascota especie;

    @Column(name = "raza", length = 80)
    private String raza;

    @Enumerated(EnumType.STRING)
    @Column(name = "sexo", nullable = false)
    private SexoMascota sexo;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "color", length = 80)
    private String color;

    @Column(name = "peso", precision = 6, scale = 2)
    private BigDecimal peso;

    @Column(name = "esterilizado", nullable = false)
    private boolean esterilizado = false;

    @Column(name = "imagen", length = 500)
    private String imagen;

    @Column(name = "observaciones", length = 1000)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoRegistro estado = EstadoRegistro.activo;

    @Column(name = "fecha_registro",
            insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

}