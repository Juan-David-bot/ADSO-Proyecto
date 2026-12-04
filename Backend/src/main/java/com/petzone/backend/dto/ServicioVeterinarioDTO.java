package com.petzone.backend.dto;

import java.math.BigDecimal;

import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.enums.ModalidadServicio;

public record ServicioVeterinarioDTO(

    Integer idServicio,

    String nombre,

    String descripcion,

    ModalidadServicio modalidad,

    BigDecimal precio,

    Integer duracionMinutos,

    EstadoRegistro estado

) {
}