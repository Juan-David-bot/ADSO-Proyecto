package com.petzone.backend.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Locale;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.petzone.backend.dto.*;
import com.petzone.backend.entities.*;
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    private final DetallePedidoRepository detallePedidoRepository;

    private final HistorialPedidoRepository historialPedidoRepository;

    private final CarritoRepository carritoRepository;

    private final DetalleCarritoRepository detalleCarritoRepository;

    private final DireccionRepository direccionRepository;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    private static final BigDecimal LIMITE_MONETARIO =
            new BigDecimal("9999999999.99");

    // CREAR PEDIDO DESDE EL CARRITO

    public PedidoDTO crear(
            String correo,
            CrearPedidoDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.realizar"
        );

        entityManager.lock(
            cliente,
            LockModeType.PESSIMISTIC_WRITE
        );

        // VALIDAR DIRECCION DEL CLIENTE

        Direccion direccion = direccionRepository
                .findByIdDireccionAndCliente_IdClienteAndEstado(

                    datos.idDireccion(),

                    cliente.getIdCliente(),

                    EstadoRegistro.activo

                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Direccion no disponible"
                    )
                );

        // OBTENER CARRITO

        Carrito carrito = carritoRepository
                .findByCliente_IdCliente(
                    cliente.getIdCliente()
                )
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El carrito esta vacio"
                    )
                );

        List<DetalleCarrito> productos =
                detalleCarritoRepository
                    .findByCarrito_IdCarritoOrderByIdDetalleAsc(
                        carrito.getIdCarrito()
                    )
                    .stream()
                    .sorted(
                        Comparator.comparing(detalle ->
                            detalle.getProducto().getIdProducto()
                        )
                    )
                    .toList();

        if (productos.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El carrito esta vacio"
            );

        }

        Pedido pedido = new Pedido();

        pedido.setCliente(cliente);

        pedido.setDireccion(direccion);

        pedido.setCodigo(generarCodigo());

        pedido.setDestinatario(
            direccion.getDestinatario()
        );

        pedido.setTelefonoEntrega(
            direccion.getTelefono()
        );

        pedido.setDireccionEntrega(
            construirDireccion(direccion)
        );

        pedido.setEstado(EstadoPedido.Pendiente);

        pedido.setStockDescontado(false);

        pedido.setObservaciones(
            normalizarOpcional(datos.observaciones())
        );

        List<DetallePedido> detalles = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;

        // VALIDAR PRODUCTOS Y CALCULAR TOTAL

        for (DetalleCarrito item : productos) {

            Producto producto = entityManager.find(

                Producto.class,

                item.getProducto().getIdProducto(),

                LockModeType.PESSIMISTIC_WRITE

            );

            if (producto == null) {

                throw new RecursoNoEncontradoException(
                    "Producto no encontrado"
                );

            }

            entityManager.refresh(
                producto,
                LockModeType.PESSIMISTIC_WRITE
            );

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

            if (
                item.getCantidad() <= 0 ||
                item.getCantidad() > producto.getStock()
            ) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente para: "
                    + producto.getNombre()
                );

            }

            BigDecimal precio = producto.getPrecio();

            BigDecimal subtotalProducto = precio.multiply(
                BigDecimal.valueOf(item.getCantidad())
            );

            subtotal = subtotal.add(subtotalProducto);

            if (subtotal.compareTo(LIMITE_MONETARIO) > 0) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido supera el limite permitido"
                );

            }

            DetallePedido detalle = new DetallePedido();

            detalle.setPedido(pedido);

            detalle.setProducto(producto);

            detalle.setCodigoProducto(
                producto.getCodigo()
            );

            detalle.setNombreProducto(
                producto.getNombre()
            );

            detalle.setCantidad(item.getCantidad());

            detalle.setPrecioUnitario(precio);

            detalles.add(detalle);

        }

        BigDecimal costoEnvio = calcularEnvio(
            direccion,
            subtotal
        );

        if (
            subtotal.add(costoEnvio)
                    .compareTo(LIMITE_MONETARIO) > 0
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El total supera el limite permitido"
            );

        }

        pedido.setSubtotal(subtotal);

        pedido.setCostoEnvio(costoEnvio);

        // GUARDAR PEDIDO Y DETALLES

        pedidoRepository.saveAndFlush(pedido);

        detallePedidoRepository.saveAllAndFlush(detalles);

        registrarHistorial(

            pedido,

            cliente.getUsuario(),

            null,

            EstadoPedido.Pendiente,

            "Pedido registrado por el cliente"

        );

        // VACIAR CARRITO

        detalleCarritoRepository
                .deleteByCarrito_IdCarrito(
                    carrito.getIdCarrito()
                );

        detalleCarritoRepository.flush();

        entityManager.refresh(pedido);

        return convertirDTO(pedido);

    }

    // LISTAR PEDIDOS DEL CLIENTE

    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPropios(String correo) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.ver"
        );

        return pedidoRepository
                .findByCliente_IdClienteOrderByFechaPedidoDesc(
                    cliente.getIdCliente()
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR PEDIDO PROPIO

    @Transactional(readOnly = true)
    public PedidoDTO consultarPropio(
            String correo,
            Integer id
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.ver"
        );

        Pedido pedido = pedidoRepository
                .findByIdPedidoAndCliente_IdCliente(
                    id,
                    cliente.getIdCliente()
                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Pedido no encontrado"
                    )
                );

        return convertirDTO(pedido);

    }

    // LISTAR PEDIDOS ADMINISTRATIVOS

    @Transactional(readOnly = true)
    public List<PedidoDTO> listar(String correo) {

        accesoService.verificar(
            correo,
            "pedidos.ver"
        );

        return pedidoRepository
                .findAllByOrderByFechaPedidoDesc()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR PEDIDO ADMINISTRATIVO

    @Transactional(readOnly = true)
    public PedidoDTO consultar(
            String correo,
            Integer id
    ) {

        accesoService.verificar(
            correo,
            "pedidos.ver"
        );

        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Pedido no encontrado"
                    )
                );

        return convertirDTO(pedido);

    }

    // CAMBIAR ESTADO DEL PEDIDO

    public PedidoDTO cambiarEstado(
            String correo,
            Integer id,
            CambiarEstadoPedidoDTO datos
    ) {

        Usuario responsable = accesoService.verificar(
            correo,
            "pedidos.estado"
        );

        Pedido pedido = obtenerPedidoBloqueado(id);

        EstadoPedido anterior = pedido.getEstado();

        EstadoPedido nuevo = datos.estado();

        if (anterior == nuevo) {

            return convertirDTO(pedido);

        }

        // CONFIRMAR Y CANCELAR SE MANEJARAN CON PAGOS

        if (
            nuevo == EstadoPedido.Confirmado ||
            nuevo == EstadoPedido.Cancelado
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este estado requiere el procedimiento de pagos"
            );

        }

        if (!transicionPermitida(anterior, nuevo)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se permite este cambio de estado"
            );

        }

        if (!pedido.isStockDescontado()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pedido no tiene inventario procesado"
            );

        }

        pedido.setEstado(nuevo);

        pedidoRepository.saveAndFlush(pedido);

        registrarHistorial(

            pedido,

            responsable,

            anterior,

            nuevo,

            normalizarOpcional(datos.observaciones())

        );

        entityManager.refresh(pedido);

        return convertirDTO(pedido);

    }

    // VALIDAR TRANSICIONES DE ESTADOS

    private boolean transicionPermitida(
            EstadoPedido anterior,
            EstadoPedido nuevo
    ) {

        return switch (anterior) {

            case Confirmado ->
                nuevo == EstadoPedido.En_preparacion;

            case En_preparacion ->
                nuevo == EstadoPedido.Enviado;

            case Enviado ->
                nuevo == EstadoPedido.Entregado;

            default -> false;

        };

    }

    // OBTENER PEDIDO BLOQUEADO

    private Pedido obtenerPedidoBloqueado(Integer id) {

        Pedido pedido = entityManager.find(

            Pedido.class,

            id,

            LockModeType.PESSIMISTIC_WRITE

        );

        if (pedido == null) {

            throw new RecursoNoEncontradoException(
                "Pedido no encontrado"
            );

        }

        return pedido;

    }

    // REGISTRAR HISTORIAL

    private void registrarHistorial(

            Pedido pedido,

            Usuario usuario,

            EstadoPedido anterior,

            EstadoPedido nuevo,

            String observaciones
    ) {

        EstadoPedidoConverter converter =
                new EstadoPedidoConverter();

        HistorialPedido historial = new HistorialPedido();

        historial.setPedido(pedido);

        historial.setUsuario(usuario);

        historial.setEstadoAnterior(
            converter.convertToDatabaseColumn(anterior)
        );

        historial.setEstadoNuevo(
            converter.convertToDatabaseColumn(nuevo)
        );

        historial.setObservaciones(observaciones);

        historialPedidoRepository.saveAndFlush(historial);

        entityManager.refresh(historial);

    }

    // CALCULAR COSTO DE ENVIO

    private BigDecimal calcularEnvio(
            Direccion direccion,
            BigDecimal subtotal
    ) {

        // TARIFA PROVISIONAL PARA DESARROLLO

        return BigDecimal.ZERO;

    }

    // CONSTRUIR DIRECCION DE ENTREGA

    private String construirDireccion(Direccion direccion) {

        String resultado = List.of(

            direccion.getDireccion(),

            direccion.getBarrio() == null
                ? "" : direccion.getBarrio(),

            direccion.getComplemento() == null
                ? "" : direccion.getComplemento(),

            direccion.getCiudad(),

            direccion.getDepartamento()

        )
        .stream()
        .filter(valor -> !valor.isBlank())
        .collect(Collectors.joining(", "));

        if (resultado.length() > 500) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La direccion de entrega supera el limite permitido"
            );

        }

        return resultado;

    }

    // GENERAR CODIGO DEL PEDIDO

    private String generarCodigo() {

        return "PED-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

    }

    // NORMALIZAR CAMPO OPCIONAL

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR PEDIDO A DTO

    private PedidoDTO convertirDTO(Pedido pedido) {

        Usuario cliente = pedido.getCliente().getUsuario();

        List<DetallePedidoDTO> productos =
                detallePedidoRepository
                    .findByPedido_IdPedidoOrderByIdDetalleAsc(
                        pedido.getIdPedido()
                    )
                    .stream()
                    .map(detalle -> new DetallePedidoDTO(

                        detalle.getProducto().getIdProducto(),

                        detalle.getCodigoProducto(),

                        detalle.getNombreProducto(),

                        detalle.getProducto().getImagen(),

                        detalle.getCantidad(),

                        detalle.getPrecioUnitario(),

                        detalle.getPrecioUnitario().multiply(
                            BigDecimal.valueOf(
                                detalle.getCantidad()
                            )
                        )

                    ))
                    .toList();

        List<HistorialPedidoDTO> historial =
                historialPedidoRepository
                    .findByPedido_IdPedidoOrderByFechaAscIdHistorialAsc(
                        pedido.getIdPedido()
                    )
                    .stream()
                    .map(registro -> new HistorialPedidoDTO(

                        registro.getEstadoAnterior(),

                        registro.getEstadoNuevo(),

                        registro.getFecha()

                    ))
                    .toList();

        return new PedidoDTO(

            pedido.getIdPedido(),

            pedido.getCodigo(),

            pedido.getCliente().getIdCliente(),

            cliente.getNombre()
                + " "
                + cliente.getApellido(),

            pedido.getDestinatario(),

            pedido.getTelefonoEntrega(),

            pedido.getDireccionEntrega(),

            pedido.getSubtotal(),

            pedido.getCostoEnvio(),

            pedido.getSubtotal().add(
                pedido.getCostoEnvio()
            ),

            pedido.getEstado(),

            pedido.isStockDescontado(),

            pedido.getObservaciones(),

            pedido.getFechaPedido(),

            pedido.getFechaActualizacion(),

            productos,

            historial

        );

    }

}