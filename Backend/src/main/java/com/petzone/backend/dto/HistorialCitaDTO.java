package com.petzone.backend.dto;

import java.time.LocalDateTime;

public record HistorialCitaDTO(

    String estadoAnterior,

    String estadoNuevo,

    LocalDateTime fecha

) {
}