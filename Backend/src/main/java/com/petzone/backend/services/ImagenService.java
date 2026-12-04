package com.petzone.backend.services;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.petzone.backend.dto.ImagenDTO;

import com.petzone.backend.entities.Producto;
import com.petzone.backend.entities.Categoria;
import com.petzone.backend.entities.Usuario;

import com.petzone.backend.enums.EstadoRegistro;

import com.petzone.backend.repositories.ProductoRepository;
import com.petzone.backend.repositories.CategoriaRepository;
import com.petzone.backend.repositories.UsuarioRepository;
import com.petzone.backend.repositories.RolPermisoRepository;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImagenService {

    private final AlmacenamientoService almacenamientoService;

    private final ProductoRepository productoRepository;

    private final CategoriaRepository categoriaRepository;

    private final UsuarioRepository usuarioRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final EntityManager entityManager;

    // CARGAR IMAGEN DE PRODUCTO

    @Transactional
    public ImagenDTO actualizarProducto(
            String correo,
            Integer idProducto,
            MultipartFile archivo
    ) {

        verificarPermiso(
            correo,
            "productos.imagenes"
        );

        Producto producto = entityManager.find(
            Producto.class,
            idProducto,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (producto == null) {

            throw new RecursoNoEncontradoException(
                "Producto no encontrado"
            );

        }

        String ruta = almacenamientoService.guardar(
            archivo,
            "productos"
        );

        producto.setImagen(ruta);

        productoRepository.saveAndFlush(producto);

        return new ImagenDTO(
            "Imagen actualizada correctamente",
            ruta
        );

    }

    // CARGAR IMAGEN DE CATEGORIA

    @Transactional
    public ImagenDTO actualizarCategoria(
            String correo,
            Integer idCategoria,
            MultipartFile archivo
    ) {

        verificarPermiso(
            correo,
            "categorias.editar"
        );

        Categoria categoria = entityManager.find(
            Categoria.class,
            idCategoria,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (categoria == null) {

            throw new RecursoNoEncontradoException(
                "Categoria no encontrada"
            );

        }

        String ruta = almacenamientoService.guardar(
            archivo,
            "categorias"
        );

        categoria.setImagen(ruta);

        categoriaRepository.saveAndFlush(categoria);

        return new ImagenDTO(
            "Imagen actualizada correctamente",
            ruta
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

        boolean autorizado = rolPermisoRepository
                .obtenerPermisosActivos(
                    usuario.getIdUsuario(),
                    EstadoRegistro.activo
                )
                .contains(permiso);

        if (!autorizado) {

            throw new AccessDeniedException(
                "No tienes permisos para gestionar imagenes"
            );

        }

    }

}