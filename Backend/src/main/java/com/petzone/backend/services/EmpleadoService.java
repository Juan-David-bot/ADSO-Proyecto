package com.petzone.backend.services;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import java.util.Objects;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;
import com.petzone.backend.exceptions.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    // Roles operativos que pueden asignarse

    private static final Set<String> ROLES_OPERATIVOS = Set.of(
        "vendedor",
        "inventario",
        "veterinario",
        "recepcionista",
        "adopciones",
        "marketing",
        "sistemas",
        "compras",
        "logistica",
        "contabilidad",
        "cajero"
    );

    // LISTAR EMPLEADOS

    @Transactional(readOnly = true)
    public List<EmpleadoDTO> listar(String correo) {

        verificarPermiso(correo, "empleados.ver");

        return empleadoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR EMPLEADO

    @Transactional(readOnly = true)
    public EmpleadoDTO consultar(
            String correo,
            Integer id
    ) {

        verificarPermiso(correo, "empleados.ver");

        return convertirDTO(obtenerEmpleado(id));

    }

    // REGISTRAR EMPLEADO

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmpleadoDTO registrar(
            String correoResponsable,
            RegistrarEmpleadoDTO datos
    ) {

        Usuario responsable = verificarPermiso(
            correoResponsable,
            "empleados.crear"
        );

        verificarPermiso(
            correoResponsable,
            "usuarios.asignar_roles"
        );

        String correo = datos.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        String documento = datos.numeroDocumento()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {

            throw new CorreoRegistradoException(
                "El correo ya se encuentra registrado"
            );

        }

        if (empleadoRepository
                .existsByTipoDocumentoAndNumeroDocumento(
                    datos.tipoDocumento(),
                    documento
                )) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El documento ya se encuentra registrado"
            );

        }

        validarEdad(datos.fechaNacimiento());

        List<Rol> roles = resolverRoles(
            responsable,
            datos.roles()
        );

        validarDatosVeterinarios(
            roles.stream().map(Rol::getNombre).toList(),
            datos.tarjetaProfesional(),
            datos.especialidad()
        );

        // Crear usuario

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.nombre().trim());
        usuario.setApellido(datos.apellido().trim());
        usuario.setCorreo(correo);
        usuario.setTelefono(datos.telefono().trim());

        usuario.setContrasena(
            passwordEncoder.encode(datos.contrasena())
        );

        usuario.setEstado(EstadoRegistro.activo);
        usuario.setCorreoVerificado(false);
        usuario.setIntentosFallidos(0);
        usuario.setVersionSesion(0);

        usuarioRepository.saveAndFlush(usuario);

        // Crear empleado

        Empleado empleado = new Empleado();

        empleado.setUsuario(usuario);

        empleado.setTipoDocumento(
            datos.tipoDocumento()
        );

        empleado.setNumeroDocumento(documento);

        empleado.setFechaNacimiento(
            datos.fechaNacimiento()
        );

        empleado.setTarjetaProfesional(
            normalizarOpcional(datos.tarjetaProfesional())
        );

        empleado.setEspecialidad(
            normalizarOpcional(datos.especialidad())
        );

        empleado.setFechaContratacion(

            datos.fechaContratacion() != null
                ? datos.fechaContratacion()
                : fechaActual()

        );

        empleadoRepository.saveAndFlush(empleado);

        // Asignar roles

        for (Rol rol : roles) {

            UsuarioRol asignacion = new UsuarioRol(
                usuario,
                rol,
                responsable
            );

            usuarioRolRepository.save(asignacion);

        }

        usuarioRolRepository.flush();

        entityManager.refresh(empleado);

        return convertirDTO(empleado);

    }

    // ACTUALIZAR EMPLEADO

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmpleadoDTO actualizar(
            String correoResponsable,
            Integer id,
            ActualizarEmpleadoDTO datos
    ) {

        Usuario responsable = verificarPermiso(
            correoResponsable,
            "empleados.editar"
        );

        Empleado empleado = obtenerEmpleado(id);

        Usuario usuario = empleado.getUsuario();

        entityManager.lock(
            usuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarCuentaProtegida(
            responsable,
            usuario
        );

        validarEdad(datos.fechaNacimiento());

        String documento = datos.numeroDocumento()
                .trim()
                .toUpperCase(Locale.ROOT);

        empleadoRepository
            .findByTipoDocumentoAndNumeroDocumento(
                datos.tipoDocumento(),
                documento
            )
            .filter(registro ->
                !registro.getIdEmpleado().equals(id)
            )
            .ifPresent(registro -> {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El documento ya esta registrado"
                );

            });

        validarDatosVeterinarios(
            obtenerRolesAsignados(usuario.getIdUsuario()),
            datos.tarjetaProfesional(),
            datos.especialidad()
        );

        usuario.setNombre(datos.nombre().trim());

        usuario.setApellido(datos.apellido().trim());

        usuario.setTelefono(datos.telefono().trim());

        empleado.setTipoDocumento(datos.tipoDocumento());

        empleado.setNumeroDocumento(documento);

        empleado.setFechaNacimiento(datos.fechaNacimiento());

        empleado.setTarjetaProfesional(
            normalizarOpcional(datos.tarjetaProfesional())
        );

        empleado.setEspecialidad(
            normalizarOpcional(datos.especialidad())
        );

        if (datos.fechaContratacion() != null) {

            empleado.setFechaContratacion(
                datos.fechaContratacion()
            );

        }

        usuarioRepository.save(usuario);

        empleadoRepository.saveAndFlush(empleado);

        return convertirDTO(empleado);

    }

    // ACTIVAR O INACTIVAR EMPLEADO

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmpleadoDTO cambiarEstado(
            String correoResponsable,
            Integer id,
            CambiarEstadoDTO datos
    ) {

        Usuario responsable = verificarPermiso(
            correoResponsable,
            "empleados.estado"
        );

        Empleado empleado = obtenerEmpleado(id);

        Usuario usuario = empleado.getUsuario();

        entityManager.lock(
            usuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarCuentaProtegida(
            responsable,
            usuario
        );

        if (Objects.equals(
                responsable.getIdUsuario(),
                usuario.getIdUsuario()
        )) {

            throw new AccessDeniedException(
                "No puedes cambiar el estado de tu propia cuenta"
            );

        }

        if (usuario.getEstado() != datos.estado()) {

            usuario.setEstado(datos.estado());

            usuario.setVersionSesion(
                usuario.getVersionSesion() + 1
            );

            usuarioRepository.saveAndFlush(usuario);

        }

        return convertirDTO(empleado);

    }

    // ACTUALIZAR ROLES DEL EMPLEADO

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public EmpleadoDTO actualizarRoles(
            String correoResponsable,
            Integer id,
            ActualizarRolesDTO datos
    ) {

        Usuario responsable = verificarPermiso(
            correoResponsable,
            "usuarios.asignar_roles"
        );

        verificarPermiso(
            correoResponsable,
            "empleados.editar"
        );

        Empleado empleado = obtenerEmpleado(id);

        Usuario usuario = empleado.getUsuario();

        entityManager.lock(
            usuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarCuentaProtegida(
            responsable,
            usuario
        );

        if (Objects.equals(
                responsable.getIdUsuario(),
                usuario.getIdUsuario()
        )) {

            throw new AccessDeniedException(
                "No puedes modificar tus propios roles"
            );

        }

        List<Rol> nuevosRoles = resolverRoles(
            responsable,
            datos.roles()
        );

        validarDatosVeterinarios(

            nuevosRoles.stream()
                    .map(Rol::getNombre)
                    .toList(),

            empleado.getTarjetaProfesional(),

            empleado.getEspecialidad()

        );

        List<UsuarioRol> actuales =
                usuarioRolRepository.findByUsuario_IdUsuario(
                    usuario.getIdUsuario()
                );

        // Eliminar roles que ya no fueron seleccionados

        for (UsuarioRol actual : actuales) {

            boolean conservar = nuevosRoles.stream()
                    .anyMatch(rol ->
                        rol.getIdRol().equals(
                            actual.getRol().getIdRol()
                        )
                    );

            if (!conservar) {

                usuarioRolRepository.delete(actual);

            }

        }

        usuarioRolRepository.flush();

        // Agregar los roles nuevos

        for (Rol rol : nuevosRoles) {

            boolean existe = usuarioRolRepository
                    .existsByUsuario_IdUsuarioAndRol_IdRol(
                        usuario.getIdUsuario(),
                        rol.getIdRol()
                    );

            if (!existe) {

                usuarioRolRepository.save(
                    new UsuarioRol(
                        usuario,
                        rol,
                        responsable
                    )
                );

            }

        }

        usuarioRolRepository.flush();

        usuario.setVersionSesion(
            usuario.getVersionSesion() + 1
        );

        usuarioRepository.saveAndFlush(usuario);

        return convertirDTO(empleado);

    }

    // LISTAR ROLES DISPONIBLES PARA ASIGNAR

    @Transactional(readOnly = true)
    public List<RolDTO> listarRoles(String correo) {

        Usuario responsable = verificarPermiso(
            correo,
            "roles.ver"
        );

        List<String> rolesResponsable =
                obtenerRolesActivos(responsable);

        List<String> permisosResponsable =
                obtenerPermisosActivos(responsable);

        return rolRepository
                .findByEstado(EstadoRegistro.activo)
                .stream()
                .filter(rol ->
                    puedeAsignarRol(
                        rolesResponsable,
                        permisosResponsable,
                        rol.getNombre()
                    )
                )
                .map(rol -> new RolDTO(
                    rol.getIdRol(),
                    rol.getNombre(),
                    rol.getDescripcion()
                ))
                .toList();

    }

    // VERIFICAR USUARIO Y PERMISO ACTUAL

    private Usuario verificarPermiso(
            String correo,
            String permiso
    ) {

        Usuario usuario = usuarioRepository
                .findByCorreoIgnoreCase(correo)
                .orElseThrow(() ->
                    new AccessDeniedException(
                        "Usuario no disponible"
                    )
                );

        if (usuario.getEstado() != EstadoRegistro.activo) {

            throw new AccessDeniedException(
                "Usuario inactivo"
            );

        }

        if (!obtenerPermisosActivos(usuario)
                .contains(permiso)) {

            throw new AccessDeniedException(
                "No tienes permisos para esta operacion"
            );

        }

        return usuario;

    }

    // OBTENER PERMISOS ACTIVOS

    private List<String> obtenerPermisosActivos(
            Usuario usuario
    ) {

        return rolPermisoRepository.obtenerPermisosActivos(
            usuario.getIdUsuario(),
            EstadoRegistro.activo
        );

    }

    // OBTENER ROLES ACTIVOS

    private List<String> obtenerRolesActivos(
            Usuario usuario
    ) {

        return usuarioRolRepository.obtenerRolesActivos(
            usuario.getIdUsuario(),
            EstadoRegistro.activo
        );

    }

    // OBTENER TODOS LOS ROLES ASIGNADOS

    private List<String> obtenerRolesAsignados(
            Integer idUsuario
    ) {

        return usuarioRolRepository
                .findByUsuario_IdUsuario(idUsuario)
                .stream()
                .map(asignacion ->
                    asignacion.getRol().getNombre()
                )
                .distinct()
                .sorted()
                .toList();

    }

    // VALIDAR ASIGNACION DE ROLES

    private boolean puedeAsignarRol(
            List<String> rolesResponsable,
            List<String> permisosResponsable,
            String rol
    ) {

        if (!permisosResponsable.contains(
                "usuarios.asignar_roles"
        )) {

            return false;

        }

        if (
            rol.equals("cliente") ||
            rol.equals("superadministrador")
        ) {

            return false;

        }

        if (rol.equals("administrador")) {

            return rolesResponsable.contains(
                        "superadministrador"
                    )
                    && permisosResponsable.contains(
                        "usuarios.asignar_privilegiados"
                    );

        }

        if (rol.equals("recursos_humanos")) {

            return rolesResponsable.contains(
                        "superadministrador"
                    )
                    || rolesResponsable.contains(
                        "administrador"
                    );

        }

        return ROLES_OPERATIVOS.contains(rol);

    }

    // RESOLVER ROLES SOLICITADOS

    private List<Rol> resolverRoles(
            Usuario responsable,
            List<String> nombres
    ) {

        if (nombres == null || nombres.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes seleccionar al menos un rol"
            );

        }

        List<String> rolesResponsable =
                obtenerRolesActivos(responsable);

        List<String> permisosResponsable =
                obtenerPermisosActivos(responsable);

        return nombres.stream()

                .map(nombre ->
                    nombre.trim()
                        .toLowerCase(Locale.ROOT)
                )

                .distinct()

                .map(nombre -> {

                    if (!puedeAsignarRol(
                            rolesResponsable,
                            permisosResponsable,
                            nombre
                    )) {

                        throw new AccessDeniedException(
                            "No puedes asignar este rol"
                        );

                    }

                    return rolRepository
                            .findByNombreAndEstado(
                                nombre,
                                EstadoRegistro.activo
                            )
                            .orElseThrow(() ->
                                new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Rol no disponible"
                                )
                            );

                })

                .toList();

    }

    // PROTEGER CUENTAS PRIVILEGIADAS

    private void verificarCuentaProtegida(
            Usuario responsable,
            Usuario objetivo
    ) {

        List<String> rolesObjetivo =
                obtenerRolesAsignados(
                    objetivo.getIdUsuario()
                );

        List<String> rolesResponsable =
                obtenerRolesActivos(responsable);

        if (rolesObjetivo.contains("superadministrador")) {

            throw new AccessDeniedException(
                "Esta cuenta esta protegida"
            );

        }

        if (
            rolesObjetivo.contains("administrador") &&
            !rolesResponsable.contains("superadministrador")
        ) {

            throw new AccessDeniedException(
                "Solo el superadministrador puede gestionar esta cuenta"
            );

        }

        if (
            rolesObjetivo.contains("recursos_humanos") &&
            !rolesResponsable.contains("superadministrador") &&
            !rolesResponsable.contains("administrador")
        ) {

            throw new AccessDeniedException(
                "No puedes gestionar esta cuenta"
            );

        }

    }

    // OBTENER EMPLEADO

    private Empleado obtenerEmpleado(Integer id) {

        return empleadoRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Empleado no encontrado"
                    )
                );

    }

    // VALIDAR EDAD

    private void validarEdad(LocalDate nacimiento) {

        if (
            nacimiento == null ||
            nacimiento.isAfter(
                fechaActual().minusYears(18)
            )
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El empleado debe ser mayor de edad"
            );

        }

    }

    // VALIDAR DATOS PROFESIONALES

    private void validarDatosVeterinarios(
            List<String> roles,
            String tarjeta,
            String especialidad
    ) {

        if (roles.contains("veterinario")) {

            if (
                tarjeta == null ||
                tarjeta.isBlank() ||
                especialidad == null ||
                especialidad.isBlank()
            ) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El veterinario requiere tarjeta profesional y especialidad"
                );

            }

        }

    }

    // FECHA LOCAL

    private LocalDate fechaActual() {

        return LocalDate.now(
            ZoneId.of("America/Bogota")
        );

    }

    // NORMALIZAR CAMPOS OPCIONALES

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR ENTIDAD A DTO

    private EmpleadoDTO convertirDTO(
            Empleado empleado
    ) {

        Usuario usuario = empleado.getUsuario();

        return new EmpleadoDTO(

            empleado.getIdEmpleado(),

            usuario.getIdUsuario(),

            empleado.getTipoDocumento(),

            empleado.getNumeroDocumento(),

            usuario.getNombre(),

            usuario.getApellido(),

            empleado.getFechaNacimiento(),

            usuario.getTelefono(),

            usuario.getCorreo(),

            obtenerRolesAsignados(
                usuario.getIdUsuario()
            ),

            empleado.getTarjetaProfesional(),

            empleado.getEspecialidad(),

            empleado.getFechaContratacion(),

            empleado.getFechaRegistro(),

            usuario.getEstado()

        );

    }

}