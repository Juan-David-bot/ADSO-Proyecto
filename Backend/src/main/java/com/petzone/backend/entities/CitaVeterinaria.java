package com.petzone.backend.entities;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.petzone.backend.enums.EstadoCita;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "citas_veterinarias")
@Getter
@Setter
@NoArgsConstructor
public class CitaVeterinaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Integer idCita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_mascota", nullable = false)
    private Mascota mascota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_servicio", nullable = false)
    private ServicioVeterinario servicio;

    @Column(name = "codigo", nullable = false,
            unique = true, length = 40)
    private String codigo;

    @Column(name = "fecha_cita", nullable = false)
    private LocalDate fechaCita;

    @Column(name = "hora_cita", nullable = false)
    private LocalTime horaCita;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Column(name = "precio_servicio", nullable = false,
            precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @Column(name = "motivo", nullable = false, length = 1000)
    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoCita estado = EstadoCita.Pendiente;

    @Column(name = "enviar_correo", nullable = false)
    private boolean notificarCorreo = true;

    @Column(name = "correo_notificacion", length = 150)
    private String correoNotificacion;

    @Column(name = "enviar_whatsapp", nullable = false)
    private boolean notificarWhatsapp = false;

    @Column(name = "whatsapp_notificacion", length = 20)
    private String whatsappNotificacion;

    @Column(name = "fecha_registro",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion",
            nullable = false,
            insertable = false,
            updatable = false)
    private LocalDateTime fechaActualizacion;

}