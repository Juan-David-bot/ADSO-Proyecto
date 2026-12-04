package com.petzone.backend.services;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Cliente;
import com.petzone.backend.entities.Empleado;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.ClienteRepository;
import com.petzone.backend.repositories.EmpleadoRepository;
import com.petzone.backend.repositories.RolPermisoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccesoService {

    private final UsuarioRepository usuarioRepository;

    private final ClienteRepository clienteRepository;

    private final EmpleadoRepository empleadoRepository;

    private final RolPermisoRepository rolPermisoRepository;

    // VERIFICAR USUARIO Y PERMISO

    public Usuario verificar(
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

        boolean autorizado = rolPermisoRepository
                .obtenerPermisosActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                )
                .contains(permiso);

        if (!autorizado) {

            throw new AccessDeniedException(
                "No tienes permisos para esta operacion"
            );

        }

        return usuario;

    }

    // OBTENER CLIENTE AUTENTICADO

    public Cliente obtenerCliente(
            String correo,
            String permiso
    ) {

        Usuario usuario = verificar(
            correo,
            permiso
        );

        return clienteRepository
                .findByUsuario_IdUsuario(
                    usuario.getIdUsuario()
                )
                .orElseThrow(() ->
                    new AccessDeniedException(
                        "Perfil de cliente no disponible"
                    )
                );

    }

    // OBTENER EMPLEADO AUTENTICADO

    public Empleado obtenerEmpleado(
            String correo,
            String permiso
    ) {

        Usuario usuario = verificar(
            correo,
            permiso
        );

        return empleadoRepository
                .findByUsuario_IdUsuario(
                    usuario.getIdUsuario()
                )
                .orElseThrow(() ->
                    new AccessDeniedException(
                        "Perfil de empleado no disponible"
                    )
                );

    }

}