package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoDTO(

    Integer idCarrito,

    List<DetalleCarritoDTO> productos,

    long cantidadTotal,

    BigDecimal subtotal,

    boolean puedeComprar

) {
}