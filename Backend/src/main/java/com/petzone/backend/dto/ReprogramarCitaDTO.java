package com.petzone.backend.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.*;

public record ReprogramarCitaDTO(

    @NotNull(message = "La fecha es obligatoria")
    @FutureOrPresent
    LocalDate fechaCita,

    @NotNull(message = "La hora es obligatoria")
    LocalTime horaCita,

    @NotBlank(message = "Debes indicar el motivo")
    @Size(max = 400)
    String motivo

) {
}