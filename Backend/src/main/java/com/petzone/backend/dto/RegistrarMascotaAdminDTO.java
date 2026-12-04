package com.petzone.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RegistrarMascotaAdminDTO(

    @Positive
    Integer idCliente,

    @Valid
    @NotNull(message = "Debes ingresar los datos de la mascota")
    GuardarMascotaDTO mascota

) {
}