package com.petzone.backend.dto;

import java.math.BigDecimal;

public record DetalleCarritoDTO(

    Integer idDetalle,

    Integer idProducto,

    String codigo,

    String nombre,

    String marca,

    String imagen,

    BigDecimal precio,

    Integer cantidad,

    Integer stock,

    BigDecimal subtotal,

    boolean disponible,

    String mensaje

) {
}