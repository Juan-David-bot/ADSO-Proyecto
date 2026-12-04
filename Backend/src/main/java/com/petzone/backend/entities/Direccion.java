package com.petzone.backend.entities;

import com.petzone.backend.enums.EstadoRegistro;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "direcciones")
@Getter
@Setter
@NoArgsConstructor
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_direccion")
    private Integer idDireccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "alias", nullable = false, length = 50)
    private String alias;

    @Column(name = "destinatario", nullable = false, length = 160)
    private String destinatario;

    @Column(name = "telefono", nullable = false, length = 20)
    private String telefono;

    @Column(name = "departamento", nullable = false, length = 80)
    private String departamento;

    @Column(name = "ciudad", nullable = false, length = 80)
    private String ciudad;

    @Column(name = "barrio", length = 100)
    private String barrio;

    @Column(name = "direccion", nullable = false, length = 200)
    private String direccion;

    @Column(name = "complemento", length = 200)
    private String complemento;

    @Column(name = "principal", nullable = false)
    private boolean principal = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoRegistro estado = EstadoRegistro.activo;

}