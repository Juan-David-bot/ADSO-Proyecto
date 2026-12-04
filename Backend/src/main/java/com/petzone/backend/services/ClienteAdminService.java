package com.petzone.backend.services;

import java.util.List;
import java.util.Locale;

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
public class ClienteAdminService {

    private final UsuarioRepository usuarioRepository;

    private final ClienteRepository clienteRepository;

    private final RolRepository rolRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final PasswordEncoder passwordEncoder;

    private final EntityManager entityManager;

    // LISTAR CLIENTES

    @Transactional(readOnly = true)
    public List<ClienteDTO> listar(String correo) {

        verificarPermiso(
            correo,
            "clientes.ver"
        );

        return clienteRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR CLIENTE

    @Transactional(readOnly = true)
    public ClienteDTO consultar(
            String correo,
            Integer id
    ) {

        verificarPermiso(
            correo,
            "clientes.ver"
        );

        Cliente cliente = obtenerCliente(id);

        return convertirDTO(cliente);

    }

    // REGISTRAR CLIENTE

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteDTO registrar(

            String correoResponsable,

            RegistrarClienteAdminDTO datos
    ) {

        Usuario responsable = verificarPermiso(
            correoResponsable,
            "clientes.crear"
        );

        String correo = datos.correo()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {

            throw new CorreoRegistradoException(
                "El correo ya se encuentra registrado"
            );

        }

        String documento = normalizarDocumento(
            datos.numeroDocumento()
        );

        validarDocumento(
            datos.tipoDocumento(),
            documento,
            null
        );

        // OBTENER ROL CLIENTE

        Rol rolCliente = rolRepository
                .findByNombreAndEstado(
                    "cliente",
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new IllegalStateException(
                        "Rol cliente no disponible"
                    )
                );

        // CREAR USUARIO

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

        // CREAR CLIENTE

        Cliente cliente = new Cliente();

        cliente.setUsuario(usuario);

        cliente.setCiudad(datos.ciudad().trim());

        cliente.setTipoDocumento(
            datos.tipoDocumento()
        );

        cliente.setNumeroDocumento(documento);

        cliente.setFechaNacimiento(
            datos.fechaNacimiento()
        );

        clienteRepository.saveAndFlush(cliente);

        // ASIGNAR ROL

        UsuarioRol asignacion = new UsuarioRol(
            usuario,
            rolCliente,
            responsable
        );

        usuarioRolRepository.saveAndFlush(asignacion);

        entityManager.refresh(usuario);

        return convertirDTO(cliente);

    }

    // ACTUALIZAR CLIENTE

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteDTO actualizar(

            String correoResponsable,

            Integer id,

            ActualizarClienteAdminDTO datos
    ) {

        verificarPermiso(
            correoResponsable,
            "clientes.editar"
        );

        Cliente cliente = obtenerCliente(id);

        Usuario usuario = cliente.getUsuario();

        entityManager.lock(
            usuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarCuentaCliente(usuario);

        String documento = normalizarDocumento(
            datos.numeroDocumento()
        );

        validarDocumento(
            datos.tipoDocumento(),
            documento,
            cliente.getIdCliente()
        );

        // ACTUALIZAR USUARIO

        usuario.setNombre(datos.nombre().trim());

        usuario.setApellido(datos.apellido().trim());

        usuario.setTelefono(datos.telefono().trim());

        // ACTUALIZAR CLIENTE

        cliente.setCiudad(datos.ciudad().trim());

        cliente.setTipoDocumento(
            datos.tipoDocumento()
        );

        cliente.setNumeroDocumento(documento);

        cliente.setFechaNacimiento(
            datos.fechaNacimiento()
        );

        usuarioRepository.save(usuario);

        clienteRepository.saveAndFlush(cliente);

        return convertirDTO(cliente);

    }

    // ACTIVAR O INACTIVAR CLIENTE

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ClienteDTO cambiarEstado(

            String correoResponsable,

            Integer id,

            CambiarEstadoDTO datos
    ) {

        verificarPermiso(
            correoResponsable,
            "clientes.estado"
        );

        Cliente cliente = obtenerCliente(id);

        Usuario usuario = cliente.getUsuario();

        entityManager.lock(
            usuario,
            LockModeType.PESSIMISTIC_WRITE
        );

        verificarCuentaCliente(usuario);

        if (usuario.getEstado() != datos.estado()) {

            usuario.setEstado(datos.estado());

            usuario.setVersionSesion(
                usuario.getVersionSesion() + 1
            );

            usuarioRepository.saveAndFlush(usuario);

        }

        return convertirDTO(cliente);

    }

    // VALIDAR DOCUMENTO DUPLICADO

    private void validarDocumento(

            TipoDocumento tipo,

            String numero,

            Integer idExcluir
    ) {

        if (tipo == null && numero == null) {

            return;

        }

        if (tipo == null || numero == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Debes indicar el tipo y numero de documento"
            );

        }

        clienteRepository
                .findByTipoDocumentoAndNumeroDocumento(
                    tipo,
                    numero
                )
                .filter(cliente ->
                    !cliente.getIdCliente().equals(idExcluir)
                )
                .ifPresent(cliente -> {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El documento ya se encuentra registrado"
                    );

                });

    }

    // VERIFICAR PERMISOS VIGENTES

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

        List<String> permisos =
                rolPermisoRepository.obtenerPermisosActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        if (!permisos.contains(permiso)) {

            throw new AccessDeniedException(
                "No tienes permisos para esta operacion"
            );

        }

        return usuario;

    }

    // PROTEGER CUENTAS ADMINISTRATIVAS

    private void verificarCuentaCliente(
            Usuario usuario
    ) {

        List<String> roles = usuarioRolRepository
                .findByUsuario_IdUsuario(
                    usuario.getIdUsuario()
                )
                .stream()
                .map(asignacion ->
                    asignacion.getRol().getNombre()
                )
                .toList();

        boolean esClienteExclusivo =
                roles.contains("cliente")
                && roles.stream().allMatch(
                    "cliente"::equals
                );

        if (!esClienteExclusivo) {

            throw new AccessDeniedException(
                "Esta cuenta no puede gestionarse desde clientes"
            );

        }

    }

    // OBTENER CLIENTE

    private Cliente obtenerCliente(Integer id) {

        return clienteRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Cliente no encontrado"
                    )
                );

    }

    // NORMALIZAR DOCUMENTO

    private String normalizarDocumento(String documento) {

        if (documento == null || documento.isBlank()) {

            return null;

        }

        return documento.trim()
                .toUpperCase(Locale.ROOT);

    }

    // CONVERTIR ENTIDAD A DTO

    private ClienteDTO convertirDTO(
            Cliente cliente
    ) {

        Usuario usuario = cliente.getUsuario();

        return new ClienteDTO(

            cliente.getIdCliente(),

            usuario.getIdUsuario(),

            usuario.getNombre(),

            usuario.getApellido(),

            usuario.getCorreo(),

            usuario.getTelefono(),

            cliente.getCiudad(),

            cliente.getTipoDocumento(),

            cliente.getNumeroDocumento(),

            cliente.getFechaNacimiento(),

            usuario.getFechaRegistro(),

            usuario.getEstado(),

            usuario.isCorreoVerificado()

        );

    }

}