package com.petzone.backend.services;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.EstadoRegistro;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class CarritoService {

    private final CarritoRepository carritoRepository;

    private final DetalleCarritoRepository
            detalleCarritoRepository;

    private final ProductoRepository productoRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    // CONSULTAR CARRITO

    @Transactional(readOnly = true)
    public CarritoDTO consultar(String correo) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "carrito.gestionar"
        );

        return carritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .map(this::convertirDTO)
                .orElseGet(this::carritoVacio);

    }

    // AGREGAR PRODUCTO

    public CarritoDTO agregar(
            String correo,
            AgregarProductoCarritoDTO datos
    ) {

        Cliente cliente = obtenerClienteBloqueado(correo);

        Producto producto = obtenerProductoDisponible(
            datos.idProducto()
        );

        Carrito carrito = obtenerOCrearCarrito(cliente);

        DetalleCarrito detalle =
                detalleCarritoRepository
                    .findByCarrito_IdCarritoAndProducto_IdProducto(
                        carrito.getIdCarrito(),
                        producto.getIdProducto()
                    )
                    .orElseGet(() -> {

                        DetalleCarrito nuevo =
                                new DetalleCarrito();

                        nuevo.setCarrito(carrito);

                        nuevo.setProducto(producto);

                        nuevo.setCantidad(0);

                        return nuevo;

                    });

        int cantidadNueva;

        try {

            cantidadNueva = Math.addExact(
                detalle.getCantidad(),
                datos.cantidad()
            );

        } catch (ArithmeticException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cantidad no valida"
            );

        }

        validarCantidad(producto, cantidadNueva);

        detalle.setCantidad(cantidadNueva);

        detalleCarritoRepository.saveAndFlush(detalle);

        return convertirDTO(carrito);

    }

    // ACTUALIZAR CANTIDAD

    public CarritoDTO actualizar(
            String correo,
            Integer idProducto,
            ActualizarCantidadDTO datos
    ) {

        Cliente cliente = obtenerClienteBloqueado(correo);

        Carrito carrito = obtenerCarrito(cliente);

        DetalleCarrito detalle = obtenerDetalle(
            carrito,
            idProducto
        );

        Producto producto = obtenerProductoDisponible(
            idProducto
        );

        validarCantidad(
            producto,
            datos.cantidad()
        );

        detalle.setCantidad(datos.cantidad());

        detalleCarritoRepository.saveAndFlush(detalle);

        return convertirDTO(carrito);

    }

    // RETIRAR PRODUCTO

    public CarritoDTO eliminar(
            String correo,
            Integer idProducto
    ) {

        Cliente cliente = obtenerClienteBloqueado(correo);

        Carrito carrito = obtenerCarrito(cliente);

        DetalleCarrito detalle = obtenerDetalle(
            carrito,
            idProducto
        );

        detalleCarritoRepository.delete(detalle);

        detalleCarritoRepository.flush();

        return convertirDTO(carrito);

    }

    // VACIAR CARRITO

    public CarritoDTO vaciar(String correo) {

        Cliente cliente = obtenerClienteBloqueado(correo);

        return carritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .map(carrito -> {

                    detalleCarritoRepository
                            .deleteByCarrito_IdCarrito(
                                carrito.getIdCarrito()
                            );

                    detalleCarritoRepository.flush();

                    return convertirDTO(carrito);

                })
                .orElseGet(this::carritoVacio);

    }

    // OBTENER CLIENTE CON BLOQUEO DE ESCRITURA

    private Cliente obtenerClienteBloqueado(
            String correo
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "carrito.gestionar"
        );

        entityManager.lock(
            cliente,
            LockModeType.PESSIMISTIC_WRITE
        );

        return cliente;

    }

    // OBTENER O CREAR CARRITO

    private Carrito obtenerOCrearCarrito(
            Cliente cliente
    ) {

        return carritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .orElseGet(() -> {

                    Carrito carrito = new Carrito();

                    carrito.setCliente(cliente);

                    return carritoRepository
                            .saveAndFlush(carrito);

                });

    }

    // OBTENER CARRITO EXISTENTE

    private Carrito obtenerCarrito(Cliente cliente) {

        return carritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Carrito no encontrado"
                    )
                );

    }

    // OBTENER PRODUCTO DEL CARRITO

    private DetalleCarrito obtenerDetalle(
            Carrito carrito,
            Integer idProducto
    ) {

        return detalleCarritoRepository
                .findByCarrito_IdCarritoAndProducto_IdProducto(
                    carrito.getIdCarrito(),
                    idProducto
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "El producto no se encuentra en el carrito"
                    )
                );

    }

    // OBTENER PRODUCTO ACTIVO

    private Producto obtenerProductoDisponible(
            Integer idProducto
    ) {

        return productoRepository
                .buscarProductoPublico(
                    idProducto,
                    EstadoRegistro.activo
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Producto no disponible"
                    )
                );

    }

    // VALIDAR CANTIDADES

    private void validarCantidad(
            Producto producto,
            Integer cantidad
    ) {

        if (cantidad == null || cantidad <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La cantidad debe ser mayor que cero"
            );

        }

        if (cantidad > producto.getStock()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Stock insuficiente para la cantidad solicitada"
            );

        }

    }

    // CONVERTIR CARRITO A DTO

    private CarritoDTO convertirDTO(Carrito carrito) {

        List<DetalleCarritoDTO> productos =
                detalleCarritoRepository
                    .findByCarrito_IdCarritoOrderByIdDetalleAsc(
                        carrito.getIdCarrito()
                    )
                    .stream()
                    .map(this::convertirDetalleDTO)
                    .toList();

        BigDecimal subtotal = productos.stream()

                .map(DetalleCarritoDTO::subtotal)

                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add
                );

        long cantidadTotal = productos.stream()

                .mapToLong(
                    DetalleCarritoDTO::cantidad
                )

                .sum();

        boolean puedeComprar =
                !productos.isEmpty()
                && productos.stream().allMatch(
                    DetalleCarritoDTO::disponible
                );

        return new CarritoDTO(

            carrito.getIdCarrito(),

            productos,

            cantidadTotal,

            subtotal,

            puedeComprar

        );

    }

    // CONVERTIR DETALLE A DTO

    private DetalleCarritoDTO convertirDetalleDTO(
            DetalleCarrito detalle
    ) {

        Producto producto = detalle.getProducto();

        boolean activo =
                producto.getEstado() == EstadoRegistro.activo
                &&
                producto.getCategoria().getEstado()
                    == EstadoRegistro.activo;

        boolean stockSuficiente =
                producto.getStock() >= detalle.getCantidad();

        boolean disponible =
                activo && stockSuficiente;

        String mensaje;

        if (!activo) {

            mensaje = "Producto no disponible";

        } else if (producto.getStock() == 0) {

            mensaje = "Producto agotado";

        } else if (!stockSuficiente) {

            mensaje = "Solo quedan "
                    + producto.getStock()
                    + " unidades disponibles";

        } else {

            mensaje = "Disponible";

        }

        BigDecimal subtotal = producto.getPrecio()

                .multiply(
                    BigDecimal.valueOf(
                        detalle.getCantidad()
                    )
                );

        return new DetalleCarritoDTO(

            detalle.getIdDetalle(),

            producto.getIdProducto(),

            producto.getCodigo(),

            producto.getNombre(),

            producto.getMarca(),

            producto.getImagen(),

            producto.getPrecio(),

            detalle.getCantidad(),

            producto.getStock(),

            subtotal,

            disponible,

            mensaje

        );

    }

    // RESPUESTA DE CARRITO VACIO

    private CarritoDTO carritoVacio() {

        return new CarritoDTO(

            null,

            List.of(),

            0L,

            BigDecimal.ZERO,

            false

        );

    }

}