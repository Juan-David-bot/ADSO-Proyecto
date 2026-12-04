package com.petzone.backend.dto;

import java.time.LocalDateTime;

public record HistorialPagoDTO(

    String estadoAnterior,

    String estadoNuevo,

    LocalDateTime fecha

) {
}