package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.EspecieProducto;

public record ProductoDTO(

    Integer idProducto,

    Integer idCategoria,
    String categoria,

    String codigo,
    String nombre,
    String marca,

    EspecieProducto especie,

    String descripcion,

    BigDecimal precio,
    BigDecimal costo,

    Integer stock,
    Integer stockMinimo,

    String imagen,

    EstadoRegistro estado,

    LocalDateTime fechaRegistro,
    LocalDateTime fechaActualizacion

) {
}