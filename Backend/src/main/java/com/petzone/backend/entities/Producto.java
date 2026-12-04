package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.EspecieProducto;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    @Column(name = "codigo", nullable = false,
            unique = true, length = 30)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "marca", nullable = false, length = 80)
    private String marca;

    @Enumerated(EnumType.STRING)
    @Column(name = "especie", nullable = false)
    private EspecieProducto especie;

    @Column(name = "descripcion", nullable = false, length = 1000)
    private String descripcion;

    @Column(name = "precio", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "costo", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal costo;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo = 5;

    @Column(name = "imagen", length = 500)
    private String imagen;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoRegistro estado = EstadoRegistro.activo;

    @Column(name = "fecha_registro", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

}