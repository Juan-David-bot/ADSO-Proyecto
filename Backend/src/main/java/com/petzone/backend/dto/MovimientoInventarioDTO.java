package com.petzone.backend.dto;

import java.time.LocalDateTime;

import com.petzone.backend.enums.TipoMovimientoInventario;

public record MovimientoInventarioDTO(

    Integer idMovimiento,

    String codigo,

    Integer idProducto,

    String codigoProducto,

    String producto,

    Integer idEmpleado,

    String empleado,

    Integer idPedido,

    TipoMovimientoInventario tipo,

    Integer cantidad,

    String motivo,

    String observaciones,

    Integer stockAnterior,

    Integer stockNuevo,

    LocalDateTime fecha

) {
}