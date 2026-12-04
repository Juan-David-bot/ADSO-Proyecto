package com.petzone.backend.services;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.ServicioVeterinario;
import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.repositories.ServicioVeterinarioRepository;
import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ServicioVeterinarioService {

    private final ServicioVeterinarioRepository
            servicioRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    // LISTAR SERVICIOS PUBLICOS

    @Transactional(readOnly = true)
    public List<ServicioVeterinarioDTO> listarPublicos() {

        return servicioRepository
                .findByEstadoOrderByNombreAsc(
                    EstadoRegistro.activo
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR SERVICIO PUBLICO

    @Transactional(readOnly = true)
    public ServicioVeterinarioDTO consultarPublico(
            Integer id
    ) {

        ServicioVeterinario servicio =
                servicioRepository
                    .findByIdServicioAndEstado(
                        id,
                        EstadoRegistro.activo
                    )
                    .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                            "Servicio no disponible"
                        )
                    );

        return convertirDTO(servicio);

    }

    // LISTAR SERVICIOS ADMINISTRATIVOS

    @Transactional(readOnly = true)
    public List<ServicioVeterinarioDTO> listar(
            String correo
    ) {

        accesoService.verificar(
            correo,
            "servicios.ver"
        );

        return servicioRepository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // REGISTRAR SERVICIO

    public ServicioVeterinarioDTO registrar(
            String correo,
            GuardarServicioVeterinarioDTO datos
    ) {

        accesoService.verificar(
            correo,
            "servicios.gestionar"
        );

        validarNombre(datos.nombre(), null);

        ServicioVeterinario servicio =
                new ServicioVeterinario();

        cargarDatos(servicio, datos);

        servicio.setEstado(EstadoRegistro.activo);

        servicioRepository.saveAndFlush(servicio);

        return convertirDTO(servicio);

    }

    // ACTUALIZAR SERVICIO

    public ServicioVeterinarioDTO actualizar(
            String correo,
            Integer id,
            GuardarServicioVeterinarioDTO datos
    ) {

        accesoService.verificar(
            correo,
            "servicios.gestionar"
        );

        ServicioVeterinario servicio =
                obtenerServicioBloqueado(id);

        validarNombre(datos.nombre(), id);

        cargarDatos(servicio, datos);

        servicioRepository.saveAndFlush(servicio);

        return convertirDTO(servicio);

    }

    // ACTIVAR O INACTIVAR SERVICIO

    public ServicioVeterinarioDTO cambiarEstado(
            String correo,
            Integer id,
            CambiarEstadoDTO datos
    ) {

        accesoService.verificar(
            correo,
            "servicios.gestionar"
        );

        ServicioVeterinario servicio =
                obtenerServicioBloqueado(id);

        servicio.setEstado(datos.estado());

        servicioRepository.saveAndFlush(servicio);

        return convertirDTO(servicio);

    }

    // OBTENER SERVICIO BLOQUEADO

    private ServicioVeterinario obtenerServicioBloqueado(
            Integer id
    ) {

        ServicioVeterinario servicio = entityManager.find(
            ServicioVeterinario.class,
            id,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (servicio == null) {

            throw new RecursoNoEncontradoException(
                "Servicio veterinario no encontrado"
            );

        }

        return servicio;

    }

    // VALIDAR NOMBRE DUPLICADO

    private void validarNombre(
            String nombre,
            Integer idExcluir
    ) {

        servicioRepository
                .findByNombreIgnoreCase(nombre.trim())
                .filter(servicio ->
                    !servicio.getIdServicio().equals(idExcluir)
                )
                .ifPresent(servicio -> {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe un servicio con ese nombre"
                    );

                });

    }

    // CARGAR DATOS

    private void cargarDatos(
            ServicioVeterinario servicio,
            GuardarServicioVeterinarioDTO datos
    ) {

        servicio.setNombre(datos.nombre().trim());

        servicio.setDescripcion(
            datos.descripcion() == null
                || datos.descripcion().isBlank()
                    ? null
                    : datos.descripcion().trim()
        );

        servicio.setModalidad(datos.modalidad());

        servicio.setPrecio(datos.precio());

        servicio.setDuracionMinutos(
            datos.duracionMinutos()
        );

    }

    // CONVERTIR A DTO

    private ServicioVeterinarioDTO convertirDTO(
            ServicioVeterinario servicio
    ) {

        return new ServicioVeterinarioDTO(

            servicio.getIdServicio(),

            servicio.getNombre(),

            servicio.getDescripcion(),

            servicio.getModalidad(),

            servicio.getPrecio(),

            servicio.getDuracionMinutos(),

            servicio.getEstado()

        );

    }

}