package com.petzone.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.List;

import com.petzone.backend.enums.EstadoCita;
import com.petzone.backend.enums.ModalidadServicio;

public record CitaVeterinariaDTO(

    Integer idCita,

    String codigo,

    Integer idMascota,

    String mascota,

    Integer idCliente,

    String cliente,

    Integer idServicio,

    String servicio,

    ModalidadServicio modalidad,

    Integer idEmpleado,

    String veterinario,

    LocalDate fechaCita,

    LocalTime horaCita,

    LocalTime horaFin,

    Integer duracionMinutos,

    BigDecimal precio,

    String telefonoContacto,

    String motivo,

    EstadoCita estado,

    boolean notificarCorreo,

    boolean notificarWhatsapp,

    LocalDateTime fechaRegistro,

    List<HistorialCitaDTO> historial

) {
}