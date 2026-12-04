package com.petzone.backend.services;

import java.util.List;
import java.util.Locale;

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
public class ProductoService {

    private final ProductoRepository productoRepository;

    private final CategoriaRepository categoriaRepository;

    private final UsuarioRepository usuarioRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final EntityManager entityManager;

    // LISTAR PRODUCTOS PUBLICOS

    @Transactional(readOnly = true)
    public List<ProductoPublicoDTO> listarPublicos() {

        return productoRepository
                .listarProductosPublicos(
                    EstadoRegistro.activo
                )
                .stream()
                .map(this::convertirPublicoDTO)
                .toList();

    }

    // CONSULTAR PRODUCTO PUBLICO

    @Transactional(readOnly = true)
    public ProductoPublicoDTO consultarPublico(Integer id) {

        Producto producto = productoRepository
                .buscarProductoPublico(
                    id,
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no disponible"
                    )
                );

        return convertirPublicoDTO(producto);

    }

    // LISTAR PRODUCTOS ADMINISTRATIVOS

    @Transactional(readOnly = true)
    public List<ProductoDTO> listar(String correo) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.ver"
        );

        boolean mostrarCosto =
                permisos.contains("productos.costos");

        return productoRepository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(producto ->
                    convertirDTO(producto, mostrarCosto)
                )
                .toList();

    }

    // CONSULTAR PRODUCTO ADMINISTRATIVO

    @Transactional(readOnly = true)
    public ProductoDTO consultar(
            String correo,
            Integer id
    ) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.ver"
        );

        Producto producto = obtenerProducto(id);

        return convertirDTO(
            producto,
            permisos.contains("productos.costos")
        );

    }

    // REGISTRAR PRODUCTO

    @Transactional
    public ProductoDTO registrar(
            String correo,
            RegistrarProductoDTO datos
    ) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.crear"
        );

        if (
            !permisos.contains("productos.precios") ||
            !permisos.contains("productos.costos")
        ) {

            throw new AccessDeniedException(
                "No tienes permisos para establecer precios y costos"
            );

        }

        String codigo = normalizarCodigo(
            datos.codigo()
        );

        if (productoRepository
                .existsByCodigoIgnoreCase(codigo)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El codigo del producto ya existe"
            );

        }

        Categoria categoria = obtenerCategoriaActiva(
            datos.idCategoria()
        );

        Producto producto = new Producto();

        producto.setCategoria(categoria);

        producto.setCodigo(codigo);

        producto.setNombre(datos.nombre().trim());

        producto.setMarca(datos.marca().trim());

        producto.setEspecie(datos.especie());

        producto.setDescripcion(
            datos.descripcion().trim()
        );

        producto.setPrecio(datos.precio());

        producto.setCosto(datos.costo());

        producto.setStock(0);

        producto.setStockMinimo(
            datos.stockMinimo()
        );

        producto.setEstado(EstadoRegistro.activo);

        productoRepository.saveAndFlush(producto);

        entityManager.refresh(producto);

        return convertirDTO(producto, true);

    }

    // ACTUALIZAR INFORMACION GENERAL

    @Transactional
    public ProductoDTO actualizar(
            String correo,
            Integer id,
            ActualizarProductoDTO datos
    ) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.editar"
        );

        Producto producto = obtenerProductoBloqueado(id);

        String codigo = normalizarCodigo(
            datos.codigo()
        );

        productoRepository
                .findByCodigoIgnoreCase(codigo)
                .filter(registro ->
                    !registro.getIdProducto().equals(id)
                )
                .ifPresent(registro -> {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El codigo ya pertenece a otro producto"
                    );

                });

        Categoria categoria;

        if (producto.getCategoria()
                .getIdCategoria()
                .equals(datos.idCategoria())) {

            categoria = producto.getCategoria();

        } else {

            categoria = obtenerCategoriaActiva(
                datos.idCategoria()
            );

        }

        producto.setCategoria(categoria);

        producto.setCodigo(codigo);

        producto.setNombre(datos.nombre().trim());

        producto.setMarca(datos.marca().trim());

        producto.setEspecie(datos.especie());

        producto.setDescripcion(
            datos.descripcion().trim()
        );

        producto.setStockMinimo(
            datos.stockMinimo()
        );

        productoRepository.saveAndFlush(producto);

        entityManager.refresh(producto);

        return convertirDTO(

            producto,

            permisos.contains("productos.costos")

        );

    }

    // ACTUALIZAR PRECIO DE VENTA

    @Transactional
    public ProductoDTO actualizarPrecio(
            String correo,
            Integer id,
            ActualizarPrecioDTO datos
    ) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.precios"
        );

        Producto producto = obtenerProductoBloqueado(id);

        producto.setPrecio(datos.precio());

        productoRepository.saveAndFlush(producto);

        entityManager.refresh(producto);

        return convertirDTO(

            producto,

            permisos.contains("productos.costos")

        );

    }

    // ACTUALIZAR COSTO DE ADQUISICION

    @Transactional
    public ProductoDTO actualizarCosto(
            String correo,
            Integer id,
            ActualizarCostoDTO datos
    ) {

        verificarPermiso(
            correo,
            "productos.costos"
        );

        Producto producto = obtenerProductoBloqueado(id);

        producto.setCosto(datos.costo());

        productoRepository.saveAndFlush(producto);

        entityManager.refresh(producto);

        return convertirDTO(producto, true);

    }

    // ACTIVAR O INACTIVAR PRODUCTO

    @Transactional
    public ProductoDTO cambiarEstado(
            String correo,
            Integer id,
            CambiarEstadoDTO datos
    ) {

        List<String> permisos = verificarPermiso(
            correo,
            "productos.estado"
        );

        Producto producto = obtenerProductoBloqueado(id);

        if (
            datos.estado() == EstadoRegistro.activo &&
            producto.getCategoria().getEstado()
                != EstadoRegistro.activo
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes activar un producto de una categoria inactiva"
            );

        }

        producto.setEstado(datos.estado());

        productoRepository.saveAndFlush(producto);

        entityManager.refresh(producto);

        return convertirDTO(

            producto,

            permisos.contains("productos.costos")

        );

    }

    // OBTENER PRODUCTO

    private Producto obtenerProducto(Integer id) {

        return productoRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no encontrado"
                    )
                );

    }

    // BLOQUEAR PRODUCTO DURANTE MODIFICACIONES

    private Producto obtenerProductoBloqueado(Integer id) {

        Producto producto = entityManager.find(
            Producto.class,
            id,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (producto == null) {

            throw new RecursoNoEncontradoException(
                "Producto no encontrado"
            );

        }

        return producto;

    }

    // OBTENER CATEGORIA ACTIVA

    private Categoria obtenerCategoriaActiva(Integer id) {

        return categoriaRepository
                .findByIdCategoriaAndEstado(
                    id,
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "La categoria no existe o esta inactiva"
                    )
                );

    }

    // NORMALIZAR CODIGO

    private String normalizarCodigo(String codigo) {

        return codigo.trim()
                .toUpperCase(Locale.ROOT);

    }

    // VERIFICAR PERMISOS VIGENTES

    private List<String> verificarPermiso(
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

        return permisos;

    }

    // CONVERTIR A DTO ADMINISTRATIVO

    private ProductoDTO convertirDTO(
            Producto producto,
            boolean mostrarCosto
    ) {

        return new ProductoDTO(

            producto.getIdProducto(),

            producto.getCategoria().getIdCategoria(),

            producto.getCategoria().getNombre(),

            producto.getCodigo(),

            producto.getNombre(),

            producto.getMarca(),

            producto.getEspecie(),

            producto.getDescripcion(),

            producto.getPrecio(),

            mostrarCosto ? producto.getCosto() : null,

            producto.getStock(),

            producto.getStockMinimo(),

            producto.getImagen(),

            producto.getEstado(),

            producto.getFechaRegistro(),

            producto.getFechaActualizacion()

        );

    }

    // CONVERTIR A DTO PUBLICO

    private ProductoPublicoDTO convertirPublicoDTO(
            Producto producto
    ) {

        return new ProductoPublicoDTO(

            producto.getIdProducto(),

            producto.getCategoria().getIdCategoria(),

            producto.getCategoria().getNombre(),

            producto.getCodigo(),

            producto.getNombre(),

            producto.getMarca(),

            producto.getEspecie(),

            producto.getDescripcion(),

            producto.getPrecio(),

            producto.getStock(),

            producto.getImagen(),

            producto.getStock() > 0

        );

    }

}