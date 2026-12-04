package com.petzone.backend.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.access.AccessDeniedException;

import com.petzone.backend.dto.UsuarioSesionDTO;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Cliente;
import com.petzone.backend.entities.Empleado;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.UsuarioRolRepository;
import com.petzone.backend.repositories.RolPermisoRepository;
import com.petzone.backend.repositories.ClienteRepository;
import com.petzone.backend.repositories.EmpleadoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    private final UsuarioRolRepository usuarioRolRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final ClienteRepository clienteRepository;

    private final EmpleadoRepository empleadoRepository;

    @Transactional(readOnly = true)
    public UsuarioSesionDTO obtenerUsuarioSesion(String correo) {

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

        List<String> roles = usuarioRolRepository
                .obtenerRolesActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        if (roles.isEmpty()) {

            throw new AccessDeniedException(
                "Usuario sin roles activos"
            );
        }

        List<String> permisos = rolPermisoRepository
                .obtenerPermisosActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                );

        Integer idCliente = clienteRepository
                .findByUsuario_IdUsuario(usuario.getIdUsuario())
                .map(Cliente::getIdCliente)
                .orElse(null);

        Integer idEmpleado = empleadoRepository
                .findByUsuario_IdUsuario(usuario.getIdUsuario())
                .map(Empleado::getIdEmpleado)
                .orElse(null);

        return new UsuarioSesionDTO(

            usuario.getIdUsuario(),

            idCliente,

            idEmpleado,

            usuario.getNombre(),

            usuario.getApellido(),

            usuario.getCorreo(),

            usuario.getTelefono(),

            usuario.isCorreoVerificado(),

            roles,

            permisos
        );
    }
}