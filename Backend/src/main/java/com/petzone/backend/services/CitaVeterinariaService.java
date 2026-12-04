package com.petzone.backend.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Objects;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.AccessDeniedException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class CitaVeterinariaService {

    private final CitaVeterinariaRepository citaRepository;

    private final HistorialCitaRepository historialRepository;

    private final MascotaRepository mascotaRepository;

    private final ServicioVeterinarioRepository servicioRepository;

    private final EmpleadoRepository empleadoRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    private static final ZoneId ZONA_HORARIA =
            ZoneId.of("America/Bogota");

    // HORARIO PROVISIONAL DE PETZONE

    private static final LocalTime APERTURA =
            LocalTime.of(8, 0);

    private static final LocalTime CIERRE =
            LocalTime.of(18, 0);

    private static final List<EstadoCita> ESTADOS_OCUPADOS =
            List.of(
                EstadoCita.Pendiente,
                EstadoCita.Confirmada,
                EstadoCita.Realizada
            );

    // AGENDAR CITA DESDE EL CLIENTE

    public CitaVeterinariaDTO agendar(
            String correo,
            AgendarCitaDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "citas.propias"
        );

        Mascota mascota = entityManager.find(
            Mascota.class,
            datos.idMascota(),
            LockModeType.PESSIMISTIC_WRITE
        );

        if (
            mascota == null ||
            mascota.getCliente() == null ||
            mascota.getEstado() != EstadoRegistro.activo ||
            !mascota.getCliente().getIdCliente()
                .equals(cliente.getIdCliente())
        ) {

            throw new RecursoNoEncontradoException(
                "Mascota no disponible"
            );

        }

        ServicioVeterinario servicio =
                servicioRepository
                    .findByIdServicioAndEstado(
                        datos.idServicio(),
                        EstadoRegistro.activo
                    )
                    .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                            "Servicio veterinario no disponible"
                        )
                    );

        validarHorario(

            datos.fechaCita(),

            datos.horaCita(),

            servicio.getDuracionMinutos()

        );

        verificarDisponibilidadMascota(

            mascota.getIdMascota(),

            datos.fechaCita(),

            datos.horaCita(),

            servicio.getDuracionMinutos(),

            null

        );

        CitaVeterinaria cita = new CitaVeterinaria();

        cita.setMascota(mascota);

        cita.setCliente(cliente);

        cita.setServicio(servicio);

        cita.setCodigo(generarCodigo());

        cita.setFechaCita(datos.fechaCita());

        cita.setHoraCita(datos.horaCita());

        cita.setDuracionMinutos(
            servicio.getDuracionMinutos()
        );

        cita.setPrecio(servicio.getPrecio());

        cita.setTelefonoContacto(
            datos.telefonoContacto().trim()
        );

        cita.setMotivo(datos.motivo().trim());

        cita.setEstado(EstadoCita.Pendiente);

        cita.setNotificarCorreo(
            datos.notificarCorreo()
        );

        cita.setNotificarWhatsapp(
            datos.notificarWhatsapp()
        );

        cita.setCorreoNotificacion(

            datos.notificarCorreo()
                ? cliente.getUsuario().getCorreo()
                : null

        );

        cita.setWhatsappNotificacion(

            datos.notificarWhatsapp()
                ? datos.telefonoContacto()
                : null

        );

        citaRepository.saveAndFlush(cita);

        registrarHistorial(

            cita,

            cliente.getUsuario(),

            null,

            EstadoCita.Pendiente,

            "Cita solicitada por el cliente"

        );

        entityManager.refresh(cita);

        return convertirDTO(cita);

    }

    // LISTAR MIS CITAS

    @Transactional(readOnly = true)
    public List<CitaVeterinariaDTO> listarPropias(
            String correo
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "citas.propias"
        );

        return citaRepository
                .findByCliente_IdClienteOrderByFechaCitaDescHoraCitaDesc(
                    cliente.getIdCliente()
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR CITA PROPIA

    @Transactional(readOnly = true)
    public CitaVeterinariaDTO consultarPropia(
            String correo,
            Integer id
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "citas.propias"
        );

        CitaVeterinaria cita = citaRepository
                .findByIdCitaAndCliente_IdCliente(
                    id,
                    cliente.getIdCliente()
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cita no encontrada"
                    )
                );

        return convertirDTO(cita);

    }

    // LISTAR CITAS ADMINISTRATIVAS

    @Transactional(readOnly = true)
    public List<CitaVeterinariaDTO> listarAdmin(
            String correo
    ) {

        Usuario usuario = accesoService.verificar(
            correo,
            "citas.ver"
        );

        List<CitaVeterinaria> citas;

        if (tieneAccesoGeneral(usuario)) {

            citas = citaRepository
                    .findAllByOrderByFechaCitaDescHoraCitaDesc();

        } else {

            Empleado empleado = accesoService.obtenerEmpleado(
                correo,
                "citas.ver"
            );

            citas = citaRepository
                    .findByEmpleado_IdEmpleadoOrderByFechaCitaDescHoraCitaDesc(
                        empleado.getIdEmpleado()
                    );

        }

        return citas.stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR CITA ADMINISTRATIVA

    @Transactional(readOnly = true)
    public CitaVeterinariaDTO consultarAdmin(
            String correo,
            Integer id
    ) {

        Usuario usuario = accesoService.verificar(
            correo,
            "citas.ver"
        );

        CitaVeterinaria cita = citaRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cita no encontrada"
                    )
                );

        if (!tieneAccesoGeneral(usuario)) {

            if (
                cita.getEmpleado() == null ||
                !cita.getEmpleado()
                    .getUsuario()
                    .getIdUsuario()
                    .equals(usuario.getIdUsuario())
            ) {

                throw new RecursoNoEncontradoException(
                    "Cita no encontrada"
                );

            }

        }

        return convertirDTO(cita);

    }

    // LISTAR VETERINARIOS ACTIVOS

    @Transactional(readOnly = true)
    public List<VeterinarioDTO> listarVeterinarios(
            String correo
    ) {

        verificarGestion(
            correo,
            "citas.asignar"
        );

        return empleadoRepository.findAll()

                .stream()

                .filter(this::esVeterinarioActivo)

                .map(empleado -> new VeterinarioDTO(

                    empleado.getIdEmpleado(),

                    nombreUsuario(
                        empleado.getUsuario()
                    ),

                    empleado.getEspecialidad(),

                    empleado.getTarjetaProfesional()

                ))

                .toList();

    }

    // ASIGNAR VETERINARIO Y CONFIRMAR

    public CitaVeterinariaDTO asignarVeterinario(
            String correo,
            Integer id,
            AsignarVeterinarioDTO datos
    ) {

        Usuario responsable = verificarGestion(
            correo,
            "citas.asignar"
        );

        CitaVeterinaria cita = obtenerCitaBloqueada(id);

        verificarCitaEditable(cita);

        entityManager.lock(
            cita.getMascota(),
            LockModeType.PESSIMISTIC_WRITE
        );

        Empleado veterinario = entityManager.find(

            Empleado.class,

            datos.idEmpleado(),

            LockModeType.PESSIMISTIC_WRITE

        );

        if (
            veterinario == null ||
            !esVeterinarioActivo(veterinario)
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Veterinario no disponible"
            );

        }

        validarHorario(

            cita.getFechaCita(),

            cita.getHoraCita(),

            cita.getDuracionMinutos()

        );

        verificarDisponibilidadMascota(

            cita.getMascota().getIdMascota(),

            cita.getFechaCita(),

            cita.getHoraCita(),

            cita.getDuracionMinutos(),

            cita.getIdCita()

        );

        verificarDisponibilidadVeterinario(

            veterinario.getIdEmpleado(),

            cita.getFechaCita(),

            cita.getHoraCita(),

            cita.getDuracionMinutos(),

            cita.getIdCita()

        );

        EstadoCita anterior = cita.getEstado();

        cita.setEmpleado(veterinario);

        cita.setEstado(EstadoCita.Confirmada);

        citaRepository.saveAndFlush(cita);

        registrarHistorial(

            cita,

            responsable,

            anterior,

            EstadoCita.Confirmada,

            "Veterinario asignado: "
                + nombreUsuario(veterinario.getUsuario())

        );

        return convertirDTO(cita);

    }

    // REPROGRAMAR CITA

    public CitaVeterinariaDTO reprogramar(
            String correo,
            Integer id,
            ReprogramarCitaDTO datos
    ) {

        Usuario responsable = verificarGestion(
            correo,
            "citas.editar"
        );

        CitaVeterinaria cita = obtenerCitaBloqueada(id);

        verificarCitaEditable(cita);

        entityManager.lock(
            cita.getMascota(),
            LockModeType.PESSIMISTIC_WRITE
        );

        validarHorario(

            datos.fechaCita(),

            datos.horaCita(),

            cita.getDuracionMinutos()

        );

        verificarDisponibilidadMascota(

            cita.getMascota().getIdMascota(),

            datos.fechaCita(),

            datos.horaCita(),

            cita.getDuracionMinutos(),

            cita.getIdCita()

        );

        if (cita.getEmpleado() != null) {

            Empleado veterinario = cita.getEmpleado();

            entityManager.lock(
                veterinario,
                LockModeType.PESSIMISTIC_WRITE
            );

            if (!esVeterinarioActivo(veterinario)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Debes asignar un veterinario activo"
                );

            }

            verificarDisponibilidadVeterinario(

                veterinario.getIdEmpleado(),

                datos.fechaCita(),

                datos.horaCita(),

                cita.getDuracionMinutos(),

                cita.getIdCita()

            );

        }

        cita.setFechaCita(datos.fechaCita());

        cita.setHoraCita(datos.horaCita());

        citaRepository.saveAndFlush(cita);

        registrarHistorial(

            cita,

            responsable,

            cita.getEstado(),

            cita.getEstado(),

            "Reprogramacion: "
                + datos.fechaCita()
                + " "
                + datos.horaCita()
                + ". "
                + datos.motivo().trim()

        );

        return convertirDTO(cita);

    }

    // CANCELAR CITA PROPIA

    public CitaVeterinariaDTO cancelarPropia(
            String correo,
            Integer id,
            CancelarCitaDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "citas.propias"
        );

        CitaVeterinaria cita = obtenerCitaBloqueada(id);

        if (
            cita.getCliente() == null ||
            !cita.getCliente().getIdCliente()
                .equals(cliente.getIdCliente())
        ) {

            throw new RecursoNoEncontradoException(
                "Cita no encontrada"
            );

        }

        return cancelar(

            cita,

            cliente.getUsuario(),

            datos.motivo()

        );

    }

    // CANCELAR CITA ADMINISTRATIVA

    public CitaVeterinariaDTO cancelarAdmin(
            String correo,
            Integer id,
            CancelarCitaDTO datos
    ) {

        Usuario responsable = verificarGestion(
            correo,
            "citas.cancelar"
        );

        CitaVeterinaria cita = obtenerCitaBloqueada(id);

        return cancelar(

            cita,

            responsable,

            datos.motivo()

        );

    }

    // PROCEDIMIENTO DE CANCELACION

    private CitaVeterinariaDTO cancelar(
            CitaVeterinaria cita,
            Usuario usuario,
            String motivo
    ) {

        if (cita.getEstado() == EstadoCita.Cancelada) {

            return convertirDTO(cita);

        }

        verificarCitaEditable(cita);

        // PROTEGER CITAS CON PAGOS ACTIVOS

        Long pagos = entityManager.createQuery("""
            SELECT COUNT(p) FROM Pago p
            WHERE p.idCita = :id
            AND p.estado IN :estados
        """, Long.class)

                .setParameter(
                    "id",
                    cita.getIdCita()
                )

                .setParameter(
                    "estados",
                    List.of(
                        EstadoPago.Pendiente,
                        EstadoPago.Aprobado,
                        EstadoPago.Reembolso_pendiente
                    )
                )

                .getSingleResult();

        if (pagos > 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La cita tiene pagos que requieren gestion"
            );

        }

        EstadoCita anterior = cita.getEstado();

        cita.setEstado(EstadoCita.Cancelada);

        citaRepository.saveAndFlush(cita);

        registrarHistorial(

            cita,

            usuario,

            anterior,

            EstadoCita.Cancelada,

            motivo.trim()

        );

        return convertirDTO(cita);

    }

    // VALIDAR HORARIO

    private void validarHorario(
            LocalDate fecha,
            LocalTime hora,
            Integer duracion
    ) {

        LocalDateTime inicio =
                LocalDateTime.of(fecha, hora);

        LocalDateTime fin =
                inicio.plusMinutes(duracion);

        if (!inicio.isAfter(
                LocalDateTime.now(ZONA_HORARIA)
        )) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La cita debe programarse para una fecha futura"
            );

        }

        if (
            hora.isBefore(APERTURA) ||
            !fin.toLocalDate().equals(fecha) ||
            fin.toLocalTime().isAfter(CIERRE)
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El horario de atencion es de 08:00 a 18:00"
            );

        }

    }

    // VERIFICAR DISPONIBILIDAD DE MASCOTA

    private void verificarDisponibilidadMascota(
            Integer idMascota,
            LocalDate fecha,
            LocalTime hora,
            Integer duracion,
            Integer idExcluir
    ) {

        List<CitaVeterinaria> citas =
                citaRepository
                    .findByMascota_IdMascotaAndFechaCitaAndEstadoIn(

                        idMascota,

                        fecha,

                        ESTADOS_OCUPADOS

                    );

        verificarCruce(

            citas,

            hora,

            duracion,

            idExcluir,

            "La mascota ya tiene una cita en ese horario"

        );

    }

    // VERIFICAR DISPONIBILIDAD DE VETERINARIO

    private void verificarDisponibilidadVeterinario(
            Integer idEmpleado,
            LocalDate fecha,
            LocalTime hora,
            Integer duracion,
            Integer idExcluir
    ) {

        List<CitaVeterinaria> citas =
                citaRepository
                    .findByEmpleado_IdEmpleadoAndFechaCitaAndEstadoIn(

                        idEmpleado,

                        fecha,

                        ESTADOS_OCUPADOS

                    );

        verificarCruce(

            citas,

            hora,

            duracion,

            idExcluir,

            "El veterinario ya tiene una cita en ese horario"

        );

    }

    // COMPROBAR CRUCE DE HORARIOS

    private void verificarCruce(
            List<CitaVeterinaria> citas,
            LocalTime hora,
            Integer duracion,
            Integer idExcluir,
            String mensaje
    ) {

        for (CitaVeterinaria cita : citas) {

            if (Objects.equals(
                    cita.getIdCita(),
                    idExcluir
            )) {

                continue;

            }

            LocalDateTime inicioNuevo =
                    LocalDateTime.of(
                        cita.getFechaCita(),
                        hora
                    );

            LocalDateTime finNuevo =
                    inicioNuevo.plusMinutes(duracion);

            LocalDateTime inicioExistente =
                    LocalDateTime.of(
                        cita.getFechaCita(),
                        cita.getHoraCita()
                    );

            LocalDateTime finExistente =
                    inicioExistente.plusMinutes(
                        cita.getDuracionMinutos()
                    );

            boolean cruce =
                    inicioNuevo.isBefore(finExistente)
                    &&
                    finNuevo.isAfter(inicioExistente);

            if (cruce) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    mensaje
                );

            }

        }

    }

    // VERIFICAR VETERINARIO ACTIVO

    private boolean esVeterinarioActivo(
            Empleado empleado
    ) {

        Usuario usuario = empleado.getUsuario();

        if (
            usuario.getEstado() != EstadoRegistro.activo ||
            empleado.getTarjetaProfesional() == null ||
            empleado.getTarjetaProfesional().isBlank()
        ) {

            return false;

        }

        return usuarioRolRepository
                .obtenerRolesActivos(

                    usuario.getIdUsuario(),

                    EstadoRegistro.activo

                )
                .contains("veterinario");

    }

    // VERIFICAR ACCESO GENERAL

    private boolean tieneAccesoGeneral(
            Usuario usuario
    ) {

        List<String> roles =
                usuarioRolRepository.obtenerRolesActivos(

                    usuario.getIdUsuario(),

                    EstadoRegistro.activo

                );

        return roles.contains("superadministrador")
                || roles.contains("administrador")
                || roles.contains("recepcionista");

    }

    // VERIFICAR PERMISOS DE GESTION

    private Usuario verificarGestion(
            String correo,
            String permiso
    ) {

        Usuario usuario = accesoService.verificar(
            correo,
            permiso
        );

        if (!tieneAccesoGeneral(usuario)) {

            throw new AccessDeniedException(
                "No tienes acceso para gestionar esta cita"
            );

        }

        return usuario;

    }

    // VERIFICAR ESTADO EDITABLE

    private void verificarCitaEditable(
            CitaVeterinaria cita
    ) {

        if (
            cita.getEstado() != EstadoCita.Pendiente &&
            cita.getEstado() != EstadoCita.Confirmada
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La cita no puede modificarse"
            );

        }

    }

    // OBTENER CITA BLOQUEADA

    private CitaVeterinaria obtenerCitaBloqueada(
            Integer id
    ) {

        CitaVeterinaria cita = entityManager.find(

            CitaVeterinaria.class,

            id,

            LockModeType.PESSIMISTIC_WRITE

        );

        if (cita == null) {

            throw new RecursoNoEncontradoException(
                "Cita no encontrada"
            );

        }

        return cita;

    }

    // REGISTRAR HISTORIAL

    private void registrarHistorial(
            CitaVeterinaria cita,
            Usuario usuario,
            EstadoCita anterior,
            EstadoCita nuevo,
            String observaciones
    ) {

        HistorialCita historial = new HistorialCita();

        historial.setCita(cita);

        historial.setUsuario(usuario);

        historial.setEstadoAnterior(

            anterior != null
                ? anterior.name()
                : null

        );

        historial.setEstadoNuevo(nuevo.name());

        historial.setObservaciones(observaciones);

        historialRepository.saveAndFlush(historial);

        entityManager.refresh(historial);

    }

    // GENERAR CODIGO

    private String generarCodigo() {

        return "CIT-" + UUID.randomUUID()

                .toString()

                .replace("-", "")

                .toUpperCase(Locale.ROOT);

    }

    // NOMBRE COMPLETO

    private String nombreUsuario(Usuario usuario) {

        return usuario.getNombre()
                + " "
                + usuario.getApellido();

    }

    // CONVERTIR CITA A DTO

    private CitaVeterinariaDTO convertirDTO(
            CitaVeterinaria cita
    ) {

        Cliente cliente = cita.getCliente();

        Empleado veterinario = cita.getEmpleado();

        List<HistorialCitaDTO> historial =
                historialRepository

                    .findByCita_IdCitaOrderByFechaAscIdHistorialAsc(
                        cita.getIdCita()
                    )

                    .stream()

                    .map(registro -> new HistorialCitaDTO(

                        registro.getEstadoAnterior(),

                        registro.getEstadoNuevo(),

                        registro.getFecha()

                    ))

                    .toList();

        return new CitaVeterinariaDTO(

            cita.getIdCita(),

            cita.getCodigo(),

            cita.getMascota().getIdMascota(),

            cita.getMascota().getNombre(),

            cliente != null
                ? cliente.getIdCliente()
                : null,

            cliente != null
                ? nombreUsuario(cliente.getUsuario())
                : null,

            cita.getServicio().getIdServicio(),

            cita.getServicio().getNombre(),

            cita.getServicio().getModalidad(),

            veterinario != null
                ? veterinario.getIdEmpleado()
                : null,

            veterinario != null
                ? nombreUsuario(veterinario.getUsuario())
                : null,

            cita.getFechaCita(),

            cita.getHoraCita(),

            cita.getHoraCita().plusMinutes(
                cita.getDuracionMinutos()
            ),

            cita.getDuracionMinutos(),

            cita.getPrecio(),

            cita.getTelefonoContacto(),

            cita.getMotivo(),

            cita.getEstado(),

            cita.isNotificarCorreo(),

            cita.isNotificarWhatsapp(),

            cita.getFechaRegistro(),

            historial

        );

    }

}