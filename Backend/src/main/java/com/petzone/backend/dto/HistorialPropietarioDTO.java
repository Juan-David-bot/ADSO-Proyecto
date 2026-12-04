package com.petzone.backend.dto;

import java.time.LocalDateTime;

public record HistorialPropietarioDTO(

    Integer idHistorial,

    Integer idCliente,

    String propietario,

    LocalDateTime fechaInicio,

    LocalDateTime fechaFin,

    String motivo,

    boolean vigente

) {
}