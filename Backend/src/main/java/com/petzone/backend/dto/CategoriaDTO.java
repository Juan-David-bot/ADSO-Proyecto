package com.petzone.backend.dto;

import java.time.LocalDateTime;

import com.petzone.backend.enums.EstadoRegistro;

public record CategoriaDTO(

    Integer idCategoria,

    String nombre,

    String descripcion,

    String imagen,

    EstadoRegistro estado,

    LocalDateTime fechaRegistro

) {
}