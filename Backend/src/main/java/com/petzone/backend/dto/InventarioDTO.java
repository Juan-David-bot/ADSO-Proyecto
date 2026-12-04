package com.petzone.backend.dto;

import com.petzone.backend.enums.EstadoRegistro;

public record InventarioDTO(

    Integer idProducto,

    String codigo,

    String nombre,

    String categoria,

    String marca,

    Integer stock,

    Integer stockMinimo,

    String imagen,

    String estadoInventario,

    EstadoRegistro estado

) {
}