package com.petzone.backend.services;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.access.AccessDeniedException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.repositories.*;
import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    private final UsuarioRepository usuarioRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final EntityManager entityManager;

    // LISTAR CATEGORIAS PUBLICAS

    @Transactional(readOnly = true)
    public List<CategoriaPublicaDTO> listarPublicas() {

        return categoriaRepository
                .findByEstadoOrderByNombreAsc(
                    EstadoRegistro.activo
                )
                .stream()
                .map(this::convertirPublicaDTO)
                .toList();

    }

    // LISTAR TODAS LAS CATEGORIAS

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listar(String correo) {

        verificarPermiso(
            correo,
            "categorias.ver"
        );

        return categoriaRepository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR CATEGORIA

    @Transactional(readOnly = true)
    public CategoriaDTO consultar(
            String correo,
            Integer id
    ) {

        verificarPermiso(
            correo,
            "categorias.ver"
        );

        Categoria categoria = obtenerCategoria(id);

        return convertirDTO(categoria);

    }

    // REGISTRAR CATEGORIA

    @Transactional
    public CategoriaDTO registrar(
            String correo,
            GuardarCategoriaDTO datos
    ) {

        verificarPermiso(
            correo,
            "categorias.crear"
        );

        String nombre = datos.nombre().trim();

        if (categoriaRepository
                .existsByNombreIgnoreCase(nombre)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La categoria ya se encuentra registrada"
            );

        }

        Categoria categoria = new Categoria();

        categoria.setNombre(nombre);

        categoria.setDescripcion(
            datos.descripcion().trim()
        );

        categoria.setEstado(
            EstadoRegistro.activo
        );

        categoriaRepository.saveAndFlush(categoria);

        entityManager.refresh(categoria);

        return convertirDTO(categoria);

    }

    // ACTUALIZAR CATEGORIA

    @Transactional
    public CategoriaDTO actualizar(
            String correo,
            Integer id,
            GuardarCategoriaDTO datos
    ) {

        verificarPermiso(
            correo,
            "categorias.editar"
        );

        Categoria categoria = obtenerCategoria(id);

        entityManager.lock(
            categoria,
            LockModeType.PESSIMISTIC_WRITE
        );

        String nombre = datos.nombre().trim();

        categoriaRepository
                .findByNombreIgnoreCase(nombre)
                .filter(registro ->
                    !registro.getIdCategoria().equals(id)
                )
                .ifPresent(registro -> {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe una categoria con ese nombre"
                    );

                });

        categoria.setNombre(nombre);

        categoria.setDescripcion(
            datos.descripcion().trim()
        );

        categoriaRepository.saveAndFlush(categoria);

        return convertirDTO(categoria);

    }

    // ACTIVAR O INACTIVAR CATEGORIA

    @Transactional
    public CategoriaDTO cambiarEstado(
            String correo,
            Integer id,
            CambiarEstadoDTO datos
    ) {

        verificarPermiso(
            correo,
            "categorias.estado"
        );

        Categoria categoria = obtenerCategoria(id);

        entityManager.lock(
            categoria,
            LockModeType.PESSIMISTIC_WRITE
        );

        categoria.setEstado(datos.estado());

        categoriaRepository.saveAndFlush(categoria);

        return convertirDTO(categoria);

    }

    // OBTENER CATEGORIA

    private Categoria obtenerCategoria(Integer id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Categoria no encontrada"
                    )
                );

    }

    // VERIFICAR PERMISOS VIGENTES

    private void verificarPermiso(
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

    }

    // CONVERTIR A DTO ADMINISTRATIVO

    private CategoriaDTO convertirDTO(
            Categoria categoria
    ) {

        return new CategoriaDTO(

            categoria.getIdCategoria(),

            categoria.getNombre(),

            categoria.getDescripcion(),

            categoria.getImagen(),

            categoria.getEstado(),

            categoria.getFechaRegistro()

        );

    }

    // CONVERTIR A DTO PUBLICO

    private CategoriaPublicaDTO convertirPublicaDTO(
            Categoria categoria
    ) {

        return new CategoriaPublicaDTO(

            categoria.getIdCategoria(),

            categoria.getNombre(),

            categoria.getDescripcion(),

            categoria.getImagen()

        );

    }

}