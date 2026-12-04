package com.petzone.backend.services;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import com.petzone.backend.dto.DireccionDTO;
import com.petzone.backend.dto.GuardarDireccionDTO;

import com.petzone.backend.entities.Usuario;
import com.petzone.backend.entities.Cliente;
import com.petzone.backend.entities.Direccion;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.ClienteRepository;
import com.petzone.backend.repositories.DireccionRepository;
import com.petzone.backend.repositories.RolPermisoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DireccionService {

    private final DireccionRepository direccionRepository;

    private final UsuarioRepository usuarioRepository;

    private final ClienteRepository clienteRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final EntityManager entityManager;

    // LISTAR DIRECCIONES

    @Transactional(readOnly = true)
    public List<DireccionDTO> listar(String correo) {

        Cliente cliente = obtenerCliente(correo);

        return direccionRepository
                .findByCliente_IdClienteAndEstadoOrderByPrincipalDescIdDireccionAsc(
                    cliente.getIdCliente(),
                    EstadoRegistro.activo
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR DIRECCION

    @Transactional(readOnly = true)
    public DireccionDTO consultar(
            String correo,
            Integer idDireccion
    ) {

        Cliente cliente = obtenerCliente(correo);

        Direccion direccion = obtenerDireccion(
            cliente.getIdCliente(),
            idDireccion
        );

        return convertirDTO(direccion);

    }

    // REGISTRAR DIRECCION

    @Transactional
    public DireccionDTO registrar(
            String correo,
            GuardarDireccionDTO datos
    ) {

        Cliente cliente = obtenerCliente(correo);

        bloquearCliente(cliente);

        boolean tienePrincipal = direccionRepository
                .findByCliente_IdClienteAndPrincipalTrueAndEstado(
                    cliente.getIdCliente(),
                    EstadoRegistro.activo
                )
                .isPresent();

        boolean seraPrincipal =
                !tienePrincipal || datos.principal();

        if (seraPrincipal) {

            quitarPrincipalActual(
                cliente.getIdCliente()
            );

        }

        Direccion direccion = new Direccion();

        direccion.setCliente(cliente);

        cargarDatos(direccion, datos);

        direccion.setEstado(EstadoRegistro.activo);

        direccion.setPrincipal(seraPrincipal);

        Direccion guardada =
                direccionRepository.saveAndFlush(direccion);

        return convertirDTO(guardada);

    }

    // ACTUALIZAR DIRECCION

    @Transactional
    public DireccionDTO actualizar(
            String correo,
            Integer idDireccion,
            GuardarDireccionDTO datos
    ) {

        Cliente cliente = obtenerCliente(correo);

        bloquearCliente(cliente);

        Direccion direccion = obtenerDireccion(
            cliente.getIdCliente(),
            idDireccion
        );

        if (datos.principal() && !direccion.isPrincipal()) {

            quitarPrincipalActual(
                cliente.getIdCliente()
            );

            direccion.setPrincipal(true);

        }

        cargarDatos(direccion, datos);

        Direccion actualizada =
                direccionRepository.saveAndFlush(direccion);

        return convertirDTO(actualizada);

    }

    // ESTABLECER DIRECCION PRINCIPAL

    @Transactional
    public DireccionDTO establecerPrincipal(
            String correo,
            Integer idDireccion
    ) {

        Cliente cliente = obtenerCliente(correo);

        bloquearCliente(cliente);

        Direccion direccion = obtenerDireccion(
            cliente.getIdCliente(),
            idDireccion
        );

        if (!direccion.isPrincipal()) {

            quitarPrincipalActual(
                cliente.getIdCliente()
            );

            direccion.setPrincipal(true);

            direccionRepository.saveAndFlush(direccion);

        }

        return convertirDTO(direccion);

    }

    // ELIMINAR LOGICAMENTE

    @Transactional
    public void eliminar(
            String correo,
            Integer idDireccion
    ) {

        Cliente cliente = obtenerCliente(correo);

        bloquearCliente(cliente);

        Direccion direccion = obtenerDireccion(
            cliente.getIdCliente(),
            idDireccion
        );

        boolean eraPrincipal = direccion.isPrincipal();

        direccion.setEstado(EstadoRegistro.inactivo);

        direccion.setPrincipal(false);

        direccionRepository.saveAndFlush(direccion);

        // Si era principal, seleccionar otra direccion

        if (eraPrincipal) {

            List<Direccion> disponibles =
                    direccionRepository
                        .findByCliente_IdClienteAndEstadoOrderByPrincipalDescIdDireccionAsc(
                            cliente.getIdCliente(),
                            EstadoRegistro.activo
                        );

            if (!disponibles.isEmpty()) {

                Direccion nuevaPrincipal =
                        disponibles.get(0);

                nuevaPrincipal.setPrincipal(true);

                direccionRepository.saveAndFlush(
                    nuevaPrincipal
                );

            }

        }

    }

    // OBTENER CLIENTE AUTENTICADO

    private Cliente obtenerCliente(String correo) {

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
                .contains("direcciones.gestionar");

        if (!autorizado) {

            throw new AccessDeniedException(
                "No tienes permisos para gestionar direcciones"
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

    // BLOQUEAR CLIENTE DURANTE MODIFICACIONES

    private void bloquearCliente(Cliente cliente) {

        entityManager.lock(
            cliente,
            LockModeType.PESSIMISTIC_WRITE
        );

    }

    // BUSCAR DIRECCION PROPIA Y ACTIVA

    private Direccion obtenerDireccion(
            Integer idCliente,
            Integer idDireccion
    ) {

        return direccionRepository
                .findByIdDireccionAndCliente_IdClienteAndEstado(
                    idDireccion,
                    idCliente,
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Direccion no encontrada"
                    )
                );

    }

    // QUITAR DIRECCION PRINCIPAL ANTERIOR

    private void quitarPrincipalActual(
            Integer idCliente
    ) {

        direccionRepository
                .findByCliente_IdClienteAndPrincipalTrueAndEstado(
                    idCliente,
                    EstadoRegistro.activo
                )
                .ifPresent(direccion -> {

                    direccion.setPrincipal(false);

                    direccionRepository.saveAndFlush(
                        direccion
                    );

                });

    }

    // CARGAR DATOS

    private void cargarDatos(
            Direccion direccion,
            GuardarDireccionDTO datos
    ) {

        direccion.setAlias(datos.alias().trim());

        direccion.setDestinatario(
            datos.destinatario().trim()
        );

        direccion.setTelefono(datos.telefono().trim());

        direccion.setDepartamento(
            datos.departamento().trim()
        );

        direccion.setCiudad(datos.ciudad().trim());

        direccion.setBarrio(
            normalizarOpcional(datos.barrio())
        );

        direccion.setDireccion(datos.direccion().trim());

        direccion.setComplemento(
            normalizarOpcional(datos.complemento())
        );

    }

    // NORMALIZAR CAMPOS OPCIONALES

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR A DTO

    private DireccionDTO convertirDTO(
            Direccion direccion
    ) {

        return new DireccionDTO(

            direccion.getIdDireccion(),

            direccion.getAlias(),

            direccion.getDestinatario(),

            direccion.getTelefono(),

            direccion.getDepartamento(),

            direccion.getCiudad(),

            direccion.getBarrio(),

            direccion.getDireccion(),

            direccion.getComplemento(),

            direccion.isPrincipal()

        );

    }

}