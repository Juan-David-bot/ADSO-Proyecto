package com.petzone.backend.dto;

import java.math.BigDecimal;

public record DetallePedidoDTO(

    Integer idProducto,

    String codigo,

    String nombre,

    String imagen,

    Integer cantidad,

    BigDecimal precioUnitario,

    BigDecimal subtotal

) {
}