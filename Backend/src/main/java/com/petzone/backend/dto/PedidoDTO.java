package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.petzone.backend.enums.EstadoPedido;

public record PedidoDTO(

    Integer idPedido,

    String codigo,

    Integer idCliente,

    String cliente,

    String destinatario,

    String telefonoEntrega,

    String direccionEntrega,

    BigDecimal subtotal,

    BigDecimal costoEnvio,

    BigDecimal total,

    EstadoPedido estado,

    boolean stockDescontado,

    String observaciones,

    LocalDateTime fechaPedido,

    LocalDateTime fechaActualizacion,

    List<DetallePedidoDTO> productos,

    List<HistorialPedidoDTO> historial

) {
}