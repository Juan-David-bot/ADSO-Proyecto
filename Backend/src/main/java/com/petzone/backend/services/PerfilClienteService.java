package com.petzone.backend.services;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.DataIntegrityViolationException;

import com.petzone.backend.dto.PerfilClienteDTO;
import com.petzone.backend.dto.ActualizarPerfilDTO;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Cliente;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.ClienteRepository;
import com.petzone.backend.repositories.RolPermisoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilClienteService {

    private final UsuarioRepository usuarioRepository;

    private final ClienteRepository clienteRepository;

    private final RolPermisoRepository rolPermisoRepository;

    // CONSULTAR PERFIL

    @Transactional(readOnly = true)
    public PerfilClienteDTO obtenerPerfil(String correo) {

        Cliente cliente = obtenerCliente(
            correo,
            "perfil.ver"
        );

        return convertirDTO(cliente);

    }

    // ACTUALIZAR PERFIL

    @Transactional
    public PerfilClienteDTO actualizarPerfil(
            String correo,
            ActualizarPerfilDTO datos
    ) {

        Cliente cliente = obtenerCliente(
            correo,
            "perfil.editar"
        );

        Usuario usuario = cliente.getUsuario();

        String documento = datos.numeroDocumento() == null
                ? null
                : datos.numeroDocumento()
                    .trim()
                    .toUpperCase(Locale.ROOT);

        // VALIDAR DOCUMENTO DUPLICADO

        if (datos.tipoDocumento() != null
                && documento != null) {

            clienteRepository
                .findByTipoDocumentoAndNumeroDocumento(
                    datos.tipoDocumento(),
                    documento
                )
                .filter(registro ->
                    !registro.getIdCliente()
                        .equals(cliente.getIdCliente())
                )
                .ifPresent(registro -> {

                    throw new DataIntegrityViolationException(
                        "Documento registrado"
                    );

                });

        }

        // ACTUALIZAR DATOS GENERALES

        usuario.setNombre(datos.nombre().trim());

        usuario.setApellido(datos.apellido().trim());

        usuario.setTelefono(datos.telefono().trim());

        // ACTUALIZAR DATOS DEL CLIENTE

        cliente.setCiudad(datos.ciudad().trim());

        cliente.setTipoDocumento(
            datos.tipoDocumento()
        );

        cliente.setNumeroDocumento(documento);

        cliente.setFechaNacimiento(
            datos.fechaNacimiento()
        );

        // GUARDAR CAMBIOS

        usuarioRepository.save(usuario);

        Cliente clienteActualizado =
                clienteRepository.saveAndFlush(cliente);

        return convertirDTO(clienteActualizado);

    }

    // OBTENER CLIENTE AUTENTICADO

    private Cliente obtenerCliente(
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

    // CONVERTIR ENTIDAD A DTO

    private PerfilClienteDTO convertirDTO(
            Cliente cliente
    ) {

        Usuario usuario = cliente.getUsuario();

        return new PerfilClienteDTO(

            usuario.getIdUsuario(),

            cliente.getIdCliente(),

            usuario.getNombre(),

            usuario.getApellido(),

            usuario.getCorreo(),

            usuario.getTelefono(),

            cliente.getCiudad(),

            cliente.getTipoDocumento(),

            cliente.getNumeroDocumento(),

            cliente.getFechaNacimiento(),

            usuario.getFechaRegistro(),

            usuario.isCorreoVerificado()

        );

    }

}