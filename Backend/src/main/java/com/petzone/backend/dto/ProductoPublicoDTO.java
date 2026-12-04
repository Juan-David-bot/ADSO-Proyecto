package com.petzone.backend.dto;

import java.math.BigDecimal;

import com.petzone.backend.enums.EspecieProducto;

public record ProductoPublicoDTO(

    Integer idProducto,

    Integer idCategoria,
    String categoria,

    String codigo,
    String nombre,
    String marca,

    EspecieProducto especie,

    String descripcion,

    BigDecimal precio,

    Integer stock,

    String imagen,

    boolean disponible

) {
}