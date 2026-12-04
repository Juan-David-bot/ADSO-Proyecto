package com.petzone.backend.dto;

import jakarta.validation.constraints.*;

import com.petzone.backend.enums.MetodoPago;

public record RegistrarPagoCitaDTO(

    @NotNull(message = "Debes seleccionar una cita")
    @Positive
    Integer idCita,

    @NotNull(message = "Debes seleccionar un metodo de pago")
    MetodoPago metodo

) {
}