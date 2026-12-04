package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.petzone.backend.enums.EstadoPago;
import com.petzone.backend.enums.MetodoPago;

public record PagoDTO(

    Integer idPago,

    Integer idPedido,

    Integer idCita,

    String codigo,

    String codigoPedido,

    MetodoPago metodo,

    BigDecimal monto,

    EstadoPago estado,

    String referencia,

    String proveedorPago,

    LocalDateTime fechaRegistro,

    LocalDateTime fechaPago,

    LocalDateTime fechaActualizacion,

    List<HistorialPagoDTO> historial

) {
}