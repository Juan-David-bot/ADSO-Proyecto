package com.petzone.backend.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class HistorialClinicoService {

    private final HistorialClinicoRepository
            historialClinicoRepository;

    private final CitaVeterinariaRepository
            citaRepository;

    private final HistorialCitaRepository
            historialCitaRepository;

    private final MascotaRepository mascotaRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    private static final ZoneId ZONA_HORARIA =
            ZoneId.of("America/Bogota");

    // REGISTRAR ATENCION CLINICA

    public HistorialClinicoDTO registrar(
            String correo,
            RegistrarHistorialClinicoDTO datos
    ) {

        Empleado veterinario = obtenerVeterinario(
            correo,
            "historial_clinico.crear"
        );

        // OBTENER Y BLOQUEAR CITA

        CitaVeterinaria cita = entityManager.find(

            CitaVeterinaria.class,

            datos.idCita(),

            LockModeType.PESSIMISTIC_WRITE

        );

        if (cita == null) {

            throw new RecursoNoEncontradoException(
                "Cita no encontrada"
            );

        }

        // VERIFICAR VETERINARIO ASIGNADO

        if (
            cita.getEmpleado() == null ||
            !cita.getEmpleado().getIdEmpleado()
                .equals(veterinario.getIdEmpleado())
        ) {

            throw new AccessDeniedException(
                "No eres el veterinario asignado a esta cita"
            );

        }

        // EVITAR REGISTROS DUPLICADOS

        if (
            historialClinicoRepository
                .existsByCita_IdCita(cita.getIdCita())
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La cita ya tiene un registro clinico"
            );

        }

        // VALIDAR ESTADO DE LA CITA

        if (cita.getEstado() != EstadoCita.Confirmada) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La cita debe estar confirmada"
            );

        }

        // VALIDAR FECHA Y HORA DE ATENCION

        LocalDateTime inicioCita =
                LocalDateTime.of(

                    cita.getFechaCita(),

                    cita.getHoraCita()

                );

        LocalDateTime ahora =
                LocalDateTime.now(ZONA_HORARIA);

        if (ahora.isBefore(inicioCita)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Todavia no ha llegado la hora de atencion"
            );

        }

        // VALIDAR PROXIMO CONTROL

        if (
            datos.proximoControl() != null &&
            !datos.proximoControl().isAfter(
                LocalDate.now(ZONA_HORARIA)
            )
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El proximo control debe tener una fecha futura"
            );

        }

        // OBTENER MASCOTA

        Mascota mascota = entityManager.find(

            Mascota.class,

            cita.getMascota().getIdMascota(),

            LockModeType.PESSIMISTIC_WRITE

        );

        if (
            mascota == null ||
            mascota.getEstado() != EstadoRegistro.activo
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La mascota no se encuentra disponible"
            );

        }

        // CREAR REGISTRO CLINICO

        HistorialClinico historial =
                new HistorialClinico();

        historial.setCita(cita);

        historial.setEmpleado(veterinario);

        historial.setPeso(datos.peso());

        historial.setValoracion(
            datos.valoracion().trim()
        );

        historial.setDiagnostico(
            datos.diagnostico().trim()
        );

        historial.setTratamiento(
            datos.tratamiento().trim()
        );

        historial.setRecomendaciones(
            datos.recomendaciones().trim()
        );

        historial.setProximoControl(
            datos.proximoControl()
        );

        historialClinicoRepository.saveAndFlush(
            historial
        );

        // ACTUALIZAR PESO DE LA MASCOTA

        mascota.setPeso(datos.peso());

        mascotaRepository.saveAndFlush(mascota);

        // FINALIZAR CITA

        cita.setEstado(EstadoCita.Realizada);

        citaRepository.saveAndFlush(cita);

        // REGISTRAR CAMBIO DE ESTADO

        registrarHistorialCita(
            cita,
            veterinario.getUsuario()
        );

        entityManager.refresh(historial);

        return convertirDTO(historial);

    }

    // LISTAR HISTORIAL DEL CLIENTE

    @Transactional(readOnly = true)
    public List<HistorialClinicoDTO> listarPropios(
            String correo
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "historial_clinico.propio"
        );

        return historialClinicoRepository

                .findByCita_Cliente_IdClienteAndCita_Mascota_Cliente_IdClienteOrderByFechaAtencionDesc(

                    cliente.getIdCliente(),

                    cliente.getIdCliente()

                )

                .stream()

                .map(this::convertirDTO)

                .toList();

    }

    // CONSULTAR HISTORIAL DE UNA MASCOTA PROPIA

    @Transactional(readOnly = true)
    public List<HistorialClinicoDTO> listarPorMascota(
            String correo,
            Integer idMascota
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "historial_clinico.propio"
        );

        mascotaRepository

                .findByIdMascotaAndCliente_IdClienteAndEstado(

                    idMascota,

                    cliente.getIdCliente(),

                    EstadoRegistro.activo

                )

                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Mascota no encontrada"
                    )
                );

        return historialClinicoRepository

                .findByCita_Mascota_IdMascotaAndCita_Cliente_IdClienteAndCita_Mascota_Cliente_IdClienteOrderByFechaAtencionDesc(

                    idMascota,

                    cliente.getIdCliente(),

                    cliente.getIdCliente()

                )

                .stream()

                .map(this::convertirDTO)

                .toList();

    }

    // LISTAR ATENCIONES DEL VETERINARIO

    @Transactional(readOnly = true)
    public List<HistorialClinicoDTO> listarVeterinario(
            String correo
    ) {

        Empleado veterinario = obtenerVeterinario(
            correo,
            "historial_clinico.ver"
        );

        return historialClinicoRepository

                .findByEmpleado_IdEmpleadoOrderByFechaAtencionDesc(

                    veterinario.getIdEmpleado()

                )

                .stream()

                .map(this::convertirDTO)

                .toList();

    }

    // CONSULTAR REGISTRO CLINICO POR CITA

    @Transactional(readOnly = true)
    public HistorialClinicoDTO consultarPorCita(
            String correo,
            Integer idCita
    ) {

        Empleado veterinario = obtenerVeterinario(
            correo,
            "historial_clinico.ver"
        );

        HistorialClinico historial =
                historialClinicoRepository

                    .findByCita_IdCitaAndEmpleado_IdEmpleado(

                        idCita,

                        veterinario.getIdEmpleado()

                    )

                    .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                            "Registro clinico no encontrado"
                        )
                    );

        return convertirDTO(historial);

    }

    // VERIFICAR VETERINARIO AUTORIZADO

    private Empleado obtenerVeterinario(
            String correo,
            String permiso
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            permiso
        );

        Usuario usuario = empleado.getUsuario();

        boolean esVeterinario =
                usuarioRolRepository

                    .obtenerRolesActivos(

                        usuario.getIdUsuario(),

                        EstadoRegistro.activo

                    )

                    .contains("veterinario");

        if (
            !esVeterinario ||
            empleado.getTarjetaProfesional() == null ||
            empleado.getTarjetaProfesional().isBlank()
        ) {

            throw new AccessDeniedException(
                "Se requiere un veterinario autorizado"
            );

        }

        return empleado;

    }

    // REGISTRAR HISTORIAL DE LA CITA

    private void registrarHistorialCita(
            CitaVeterinaria cita,
            Usuario usuario
    ) {

        HistorialCita historial = new HistorialCita();

        historial.setCita(cita);

        historial.setUsuario(usuario);

        historial.setEstadoAnterior(
            EstadoCita.Confirmada.name()
        );

        historial.setEstadoNuevo(
            EstadoCita.Realizada.name()
        );

        historial.setObservaciones(
            "Atencion veterinaria registrada correctamente"
        );

        historialCitaRepository.saveAndFlush(historial);

    }

    // CONVERTIR REGISTRO CLINICO A DTO

    private HistorialClinicoDTO convertirDTO(
            HistorialClinico historial
    ) {

        CitaVeterinaria cita = historial.getCita();

        Mascota mascota = cita.getMascota();

        Empleado veterinario = historial.getEmpleado();

        Usuario usuario = veterinario.getUsuario();

        String nombreVeterinario =
                usuario.getNombre()
                + " "
                + usuario.getApellido();

        return new HistorialClinicoDTO(

            historial.getIdHistorial(),

            cita.getIdCita(),

            cita.getCodigo(),

            mascota.getIdMascota(),

            mascota.getNombre(),

            mascota.getEspecie(),

            mascota.getRaza(),

            veterinario.getIdEmpleado(),

            nombreVeterinario,

            veterinario.getTarjetaProfesional(),

            cita.getServicio().getNombre(),

            historial.getPeso(),

            historial.getValoracion(),

            historial.getDiagnostico(),

            historial.getTratamiento(),

            historial.getRecomendaciones(),

            historial.getProximoControl(),

            historial.getFechaAtencion()

        );

    }

}