package com.petzone.backend.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;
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
public class MascotaService {

    private final MascotaRepository mascotaRepository;

    private final ClienteRepository clienteRepository;

    private final HistorialPropietarioRepository
            historialPropietarioRepository;

    private final AccesoService accesoService;

    private final AlmacenamientoService almacenamientoService;

    private final UsuarioRolRepository usuarioRolRepository;

    private final EntityManager entityManager;

    // LISTAR MASCOTAS DEL CLIENTE

    @Transactional(readOnly = true)
    public List<MascotaDTO> listarPropias(String correo) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "mascotas.propias"
        );

        return mascotaRepository
                .findByCliente_IdClienteAndEstadoOrderByNombreAsc(
                    cliente.getIdCliente(),
                    EstadoRegistro.activo
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR MASCOTA PROPIA

    @Transactional(readOnly = true)
    public MascotaDTO consultarPropia(
            String correo,
            Integer id
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "mascotas.propias"
        );

        return convertirDTO(
            obtenerMascotaPropia(cliente, id)
        );

    }

    // REGISTRAR MASCOTA DESDE EL CLIENTE

    public MascotaDTO registrarPropia(
            String correo,
            GuardarMascotaDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "mascotas.propias"
        );

        return registrarMascota(
            cliente,
            datos,
            "Registro realizado por el propietario"
        );

    }

    // ACTUALIZAR MASCOTA PROPIA

    public MascotaDTO actualizarPropia(
            String correo,
            Integer id,
            GuardarMascotaDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "mascotas.propias"
        );

        Mascota mascota = obtenerMascotaBloqueada(id);

        verificarPropietario(mascota, cliente);

        cargarDatos(mascota, datos);

        mascotaRepository.saveAndFlush(mascota);

        return convertirDTO(mascota);

    }

    // LISTAR MASCOTAS ADMINISTRATIVAS

    @Transactional(readOnly = true)
    public List<MascotaDTO> listar(String correo) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.ver"
        );

        return mascotaRepository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR MASCOTA ADMINISTRATIVA

    @Transactional(readOnly = true)
    public MascotaDTO consultar(
            String correo,
            Integer id
    ) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.ver"
        );

        return convertirDTO(obtenerMascota(id));

    }

    // REGISTRAR MASCOTA DESDE ADMINISTRACION

    public MascotaDTO registrarAdmin(
            String correo,
            RegistrarMascotaAdminDTO datos
    ) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.crear"
        );

        Cliente cliente = null;

        if (datos.idCliente() != null) {

            cliente = clienteRepository
                    .findById(datos.idCliente())
                    .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                            "Cliente no encontrado"
                        )
                    );

            if (
                cliente.getUsuario().getEstado()
                    != EstadoRegistro.activo
            ) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El cliente se encuentra inactivo"
                );

            }

        }

        return registrarMascota(
            cliente,
            datos.mascota(),
            "Registro realizado por administracion"
        );

    }

    // ACTUALIZAR MASCOTA DESDE ADMINISTRACION

    public MascotaDTO actualizarAdmin(
            String correo,
            Integer id,
            GuardarMascotaDTO datos
    ) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.editar"
        );

        Mascota mascota = obtenerMascotaBloqueada(id);

        cargarDatos(mascota, datos);

        mascotaRepository.saveAndFlush(mascota);

        return convertirDTO(mascota);

    }

    // REGISTRAR MASCOTA E HISTORIAL

    private MascotaDTO registrarMascota(
            Cliente cliente,
            GuardarMascotaDTO datos,
            String motivo
    ) {

        Mascota mascota = new Mascota();

        mascota.setCliente(cliente);

        mascota.setEstado(EstadoRegistro.activo);

        cargarDatos(mascota, datos);

        mascotaRepository.saveAndFlush(mascota);

        if (cliente != null) {

            HistorialPropietario historial =
                    new HistorialPropietario();

            historial.setMascota(mascota);

            historial.setCliente(cliente);

            historial.setFechaInicio(
                LocalDateTime.now(
                    ZoneId.of("America/Bogota")
                )
            );

            historial.setMotivo(motivo);

            historialPropietarioRepository.saveAndFlush(
                historial
            );

        }

        entityManager.refresh(mascota);

        return convertirDTO(mascota);

    }

    // CONSULTAR HISTORIAL DE PROPIETARIOS

    @Transactional(readOnly = true)
    public List<HistorialPropietarioDTO> listarPropietarios(
            String correo,
            Integer id
    ) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.ver"
        );

        obtenerMascota(id);

        return historialPropietarioRepository
                .findByMascota_IdMascotaOrderByFechaInicioDesc(id)
                .stream()
                .map(historial ->
                    new HistorialPropietarioDTO(

                        historial.getIdHistorial(),

                        historial.getCliente().getIdCliente(),

                        nombrePropietario(
                            historial.getCliente()
                        ),

                        historial.getFechaInicio(),

                        historial.getFechaFin(),

                        historial.getMotivo(),

                        historial.getFechaFin() == null

                    )
                )
                .toList();

    }

    // ACTUALIZAR IMAGEN DESDE EL CLIENTE

    public ImagenDTO actualizarImagenPropia(
            String correo,
            Integer id,
            MultipartFile archivo
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "mascotas.propias"
        );

        Mascota mascota = obtenerMascotaBloqueada(id);

        verificarPropietario(mascota, cliente);

        return guardarImagen(mascota, archivo);

    }

    // ACTUALIZAR IMAGEN DESDE ADMINISTRACION

    public ImagenDTO actualizarImagenAdmin(
            String correo,
            Integer id,
            MultipartFile archivo
    ) {

        verificarAccesoAdministrativo(
            correo,
            "mascotas.editar"
        );

        Mascota mascota = obtenerMascotaBloqueada(id);

        return guardarImagen(mascota, archivo);

    }

    // GUARDAR IMAGEN DE MASCOTA

    private ImagenDTO guardarImagen(
            Mascota mascota,
            MultipartFile archivo
    ) {

        String ruta = almacenamientoService.guardar(
            archivo,
            "mascotas"
        );

        mascota.setImagen(ruta);

        mascotaRepository.saveAndFlush(mascota);

        return new ImagenDTO(
            "Imagen actualizada correctamente",
            ruta
        );

    }

    // VERIFICAR ACCESO A IMAGEN PRIVADA

    @Transactional(readOnly = true)
    public void verificarAccesoImagen(
            String correo,
            String nombreArchivo
    ) {

        String ruta =
                "/api/imagenes/mascotas/" + nombreArchivo;

        Mascota mascota = mascotaRepository
                .findByImagen(ruta)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Imagen no encontrada"
                    )
                );

        // INTENTAR ACCESO COMO PROPIETARIO

        try {

            Cliente cliente = accesoService.obtenerCliente(
                correo,
                "mascotas.propias"
            );

            verificarPropietario(mascota, cliente);

            return;

        } catch (AccessDeniedException |
                 RecursoNoEncontradoException exception) {

            // COMPROBAR ACCESO ADMINISTRATIVO

        }

        verificarAccesoAdministrativo(
            correo,
            "mascotas.ver"
        );

    }

    // VERIFICAR ACCESO ADMINISTRATIVO

    private void verificarAccesoAdministrativo(
            String correo,
            String permiso
    ) {

        Usuario usuario = accesoService.verificar(
            correo,
            permiso
        );

        List<String> roles =
                usuarioRolRepository.obtenerRolesActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        boolean accesoGeneral =
                roles.contains("superadministrador") ||
                roles.contains("administrador") ||
                roles.contains("recepcionista") ||
                roles.contains("adopciones");

        if (!accesoGeneral) {

            throw new AccessDeniedException(
                "No tienes acceso general a las mascotas"
            );

        }

    }

    // VERIFICAR PROPIETARIO

    private void verificarPropietario(
            Mascota mascota,
            Cliente cliente
    ) {

        if (
            mascota.getCliente() == null ||
            !mascota.getCliente().getIdCliente()
                .equals(cliente.getIdCliente()) ||
            mascota.getEstado() != EstadoRegistro.activo
        ) {

            throw new RecursoNoEncontradoException(
                "Mascota no encontrada"
            );

        }

    }

    // OBTENER MASCOTA PROPIA

    private Mascota obtenerMascotaPropia(
            Cliente cliente,
            Integer id
    ) {

        return mascotaRepository
                .findByIdMascotaAndCliente_IdClienteAndEstado(

                    id,

                    cliente.getIdCliente(),

                    EstadoRegistro.activo

                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Mascota no encontrada"
                    )
                );

    }

    // OBTENER MASCOTA

    private Mascota obtenerMascota(Integer id) {

        return mascotaRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Mascota no encontrada"
                    )
                );

    }

    // BLOQUEAR MASCOTA DURANTE MODIFICACIONES

    private Mascota obtenerMascotaBloqueada(Integer id) {

        Mascota mascota = entityManager.find(

            Mascota.class,

            id,

            LockModeType.PESSIMISTIC_WRITE

        );

        if (mascota == null) {

            throw new RecursoNoEncontradoException(
                "Mascota no encontrada"
            );

        }

        return mascota;

    }

    // CARGAR DATOS GENERALES

    private void cargarDatos(
            Mascota mascota,
            GuardarMascotaDTO datos
    ) {

        mascota.setNombre(datos.nombre().trim());

        mascota.setEspecie(datos.especie());

        mascota.setRaza(
            normalizarOpcional(datos.raza())
        );

        mascota.setSexo(datos.sexo());

        mascota.setFechaNacimiento(
            datos.fechaNacimiento()
        );

        mascota.setColor(
            normalizarOpcional(datos.color())
        );

        mascota.setPeso(datos.peso());

        mascota.setEsterilizado(
            datos.esterilizado()
        );

        mascota.setObservaciones(
            normalizarOpcional(datos.observaciones())
        );

    }

    // CALCULAR EDAD EN AÑOS

    private Integer calcularEdad(LocalDate nacimiento) {

        if (nacimiento == null) {

            return null;

        }

        return Period.between(

            nacimiento,

            LocalDate.now(
                ZoneId.of("America/Bogota")
            )

        ).getYears();

    }

    // NOMBRE DEL PROPIETARIO

    private String nombrePropietario(Cliente cliente) {

        if (cliente == null) {

            return null;

        }

        Usuario usuario = cliente.getUsuario();

        return usuario.getNombre()
                + " "
                + usuario.getApellido();

    }

    // NORMALIZAR CAMPOS OPCIONALES

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR A DTO

    private MascotaDTO convertirDTO(Mascota mascota) {

        Cliente cliente = mascota.getCliente();

        return new MascotaDTO(

            mascota.getIdMascota(),

            cliente != null
                ? cliente.getIdCliente()
                : null,

            nombrePropietario(cliente),

            mascota.getNombre(),

            mascota.getEspecie(),

            mascota.getRaza(),

            mascota.getSexo(),

            mascota.getFechaNacimiento(),

            calcularEdad(
                mascota.getFechaNacimiento()
            ),

            mascota.getColor(),

            mascota.getPeso(),

            mascota.isEsterilizado(),

            mascota.getImagen(),

            mascota.getObservaciones(),

            mascota.getEstado(),

            mascota.getFechaRegistro()

        );

    }

}