package com.petzone.backend.services;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.entities.*;
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class InventarioPedidoService {

    private final DetallePedidoRepository detallePedidoRepository;

    private final MovimientoInventarioRepository movimientoRepository;

    private final ProductoRepository productoRepository;

    private final EntityManager entityManager;

    // DESCONTAR EXISTENCIAS

    public void descontar(
            Pedido pedido,
            Empleado empleado
    ) {

        if (pedido.isStockDescontado()) {
            return;
        }

        procesarMovimientos(
            pedido,
            empleado,
            TipoMovimientoInventario.Salida
        );

        pedido.setStockDescontado(true);

    }

    // DEVOLVER EXISTENCIAS

    public void devolver(
            Pedido pedido,
            Empleado empleado
    ) {

        if (!pedido.isStockDescontado()) {
            return;
        }

        procesarMovimientos(
            pedido,
            empleado,
            TipoMovimientoInventario.Entrada
        );

        pedido.setStockDescontado(false);

    }

    // PROCESAR MOVIMIENTOS

    private void procesarMovimientos(
            Pedido pedido,
            Empleado empleado,
            TipoMovimientoInventario tipo
    ) {

        List<DetallePedido> detalles =
                detallePedidoRepository
                    .findByPedido_IdPedidoOrderByIdDetalleAsc(
                        pedido.getIdPedido()
                    )
                    .stream()
                    .sorted(
                        Comparator.comparing(detalle ->
                            detalle.getProducto().getIdProducto()
                        )
                    )
                    .toList();

        if (detalles.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pedido no contiene productos"
            );

        }

        for (DetallePedido detalle : detalles) {

            Producto producto = entityManager.find(

                Producto.class,

                detalle.getProducto().getIdProducto(),

                LockModeType.PESSIMISTIC_WRITE

            );

            entityManager.refresh(
                producto,
                LockModeType.PESSIMISTIC_WRITE
            );

            boolean movimientoExistente =
                    movimientoRepository
                        .existsByIdPedidoAndProducto_IdProductoAndTipo(

                            pedido.getIdPedido(),

                            producto.getIdProducto(),

                            tipo

                        );

            if (movimientoExistente) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El movimiento de inventario ya fue registrado"
                );

            }

            int anterior = producto.getStock();

            int cantidad = detalle.getCantidad();

            int nuevo;

            if (tipo == TipoMovimientoInventario.Salida) {

                if (
                    producto.getEstado() != EstadoRegistro.activo ||
                    producto.getCategoria().getEstado()
                        != EstadoRegistro.activo
                ) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Producto no disponible: "
                        + producto.getNombre()
                    );

                }

                if (cantidad > anterior) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para: "
                        + producto.getNombre()
                    );

                }

                nuevo = anterior - cantidad;

            } else {

                try {

                    nuevo = Math.addExact(
                        anterior,
                        cantidad
                    );

                } catch (ArithmeticException exception) {

                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No es posible devolver las existencias"
                    );

                }

            }

            MovimientoInventario movimiento =
                    new MovimientoInventario();

            movimiento.setProducto(producto);

            movimiento.setEmpleado(empleado);

            movimiento.setIdPedido(
                pedido.getIdPedido()
            );

            movimiento.setCodigo(
                generarCodigo(tipo)
            );

            movimiento.setTipo(tipo);

            movimiento.setCantidad(cantidad);

            movimiento.setMotivo(

                tipo == TipoMovimientoInventario.Salida
                    ? "Venta de productos"
                    : "Cancelacion de pedido"

            );

            movimiento.setObservaciones(
                "Pedido: " + pedido.getCodigo()
            );

            movimiento.setStockAnterior(anterior);

            movimiento.setStockNuevo(nuevo);

            producto.setStock(nuevo);

            productoRepository.saveAndFlush(producto);

            movimientoRepository.saveAndFlush(movimiento);

        }

    }

    // GENERAR CODIGO DE MOVIMIENTO

    private String generarCodigo(
            TipoMovimientoInventario tipo
    ) {

        String prefijo =
                tipo == TipoMovimientoInventario.Salida
                    ? "SAL-"
                    : "ENT-";

        return prefijo + UUID.randomUUID()

                .toString()

                .replace("-", "")

                .toUpperCase(Locale.ROOT);

    }

}