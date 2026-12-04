package com.petzone.backend.dto;

import java.math.BigDecimal;

import com.petzone.backend.enums.EspecieProducto;

public record FavoritoDTO(

    Integer idProducto,

    Integer idCategoria,

    String categoria,

    String nombre,

    String marca,

    String imagen,

    EspecieProducto especie,

    BigDecimal precio,

    Integer stock,

    boolean disponible

) {
}