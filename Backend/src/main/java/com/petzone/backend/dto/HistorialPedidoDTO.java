package com.petzone.backend.dto;

import java.time.LocalDateTime;

public record HistorialPedidoDTO(

    String estadoAnterior,

    String estadoNuevo,

    LocalDateTime fecha

) {
}