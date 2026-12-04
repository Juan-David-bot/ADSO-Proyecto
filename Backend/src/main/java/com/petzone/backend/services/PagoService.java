package com.petzone.backend.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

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
public class PagoService {

    private final PagoRepository pagoRepository;

    private final HistorialPagoRepository historialPagoRepository;

    private final PedidoRepository pedidoRepository;

    private final HistorialPedidoRepository historialPedidoRepository;

    private final InventarioPedidoService inventarioPedidoService;

    private final AccesoService accesoService;

    private final EntityManager entityManager;

    // REGISTRAR PAGO DESDE EL CLIENTE

    public PagoDTO registrar(
            String correo,
            RegistrarPagoDTO datos
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.realizar"
        );

        Pedido pedido = obtenerPedidoBloqueado(
            datos.idPedido()
        );

        if (!pedido.getCliente()
                .getIdCliente()
                .equals(cliente.getIdCliente())) {

            throw new RecursoNoEncontradoException(
                "Pedido no encontrado"
            );

        }

        return crearPago(
            pedido,
            cliente.getUsuario(),
            null,
            datos.metodo()
        );

    }

    // REGISTRAR PAGO DESDE ADMINISTRACION

    public PagoDTO registrarAdmin(
            String correo,
            RegistrarPagoDTO datos
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            "pagos.registrar"
        );

        Pedido pedido = obtenerPedidoBloqueado(
            datos.idPedido()
        );

        return crearPago(

            pedido,

            empleado.getUsuario(),

            empleado,

            datos.metodo()

        );

    }

    // CREAR REGISTRO DE PAGO

    private PagoDTO crearPago(
            Pedido pedido,
            Usuario responsable,
            Empleado empleado,
            MetodoPago metodo
    ) {

        // PSE REQUIERE UNA PASARELA REAL

        if (metodo == MetodoPago.PSE) {

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de pagos PSE aun no esta disponible"
            );

        }

        if (pedido.getEstado() != EstadoPedido.Pendiente) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pedido no admite nuevos pagos"
            );

        }

        List<Pago> existentes =
                pagoRepository
                    .findByPedido_IdPedidoOrderByFechaRegistroDesc(
                        pedido.getIdPedido()
                    );

        for (Pago existente : existentes) {

            if (
                existente.getEstado() == EstadoPago.Aprobado ||
                existente.getEstado() == EstadoPago.Reembolso_pendiente
            ) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido ya tiene un pago procesado"
                );

            }

            if (existente.getEstado() == EstadoPago.Pendiente) {

                if (existente.getMetodo() == metodo) {

                    return convertirDTO(existente);

                }

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pedido ya tiene un pago pendiente"
                );

            }

        }

        BigDecimal monto = pedido.getSubtotal()
                .add(pedido.getCostoEnvio());

        if (monto.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El monto del pago debe ser mayor que cero"
            );

        }

        Pago pago = new Pago();

        pago.setPedido(pedido);

        pago.setEmpleado(empleado);

        pago.setCodigo(generarCodigo());

        pago.setMetodo(metodo);

        pago.setMonto(monto);

        pago.setEstado(EstadoPago.Pendiente);

        pagoRepository.saveAndFlush(pago);

        registrarHistorialPago(

            pago,

            responsable,

            null,

            EstadoPago.Pendiente,

            "Pago registrado"

        );

        entityManager.refresh(pago);

        return convertirDTO(pago);

    }

    // CONFIRMAR PAGO PRESENCIAL

    public PagoDTO confirmarPresencial(
            String correo,
            Integer idPago,
            ConfirmarPagoDTO datos
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            "pagos.confirmar_presencial"
        );

        Pago pago = obtenerPagoPedidoBloqueado(idPago);

        Pedido pedido = pago.getPedido();

        if (pago.getMetodo() != MetodoPago.Presencial) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Los pagos PSE no pueden aprobarse manualmente"
            );

        }

        // EVITAR PROCESAMIENTO DUPLICADO

        if (pago.getEstado() == EstadoPago.Aprobado) {

            return convertirDTO(pago);

        }

        if (
            pago.getEstado() != EstadoPago.Pendiente ||
            pedido.getEstado() != EstadoPedido.Pendiente
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pago no puede ser confirmado"
            );

        }

        boolean pagado =
                pagoRepository.existsByPedido_IdPedidoAndEstado(

                    pedido.getIdPedido(),

                    EstadoPago.Aprobado

                );

        boolean reembolsoPendiente =
                pagoRepository.existsByPedido_IdPedidoAndEstado(

                    pedido.getIdPedido(),

                    EstadoPago.Reembolso_pendiente

                );

        if (pagado || reembolsoPendiente) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pedido ya tiene un pago procesado"
            );

        }

        BigDecimal totalPedido =
                pedido.getSubtotal().add(
                    pedido.getCostoEnvio()
                );

        if (pago.getMonto().compareTo(totalPedido) != 0) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El monto no coincide con el total del pedido"
            );

        }

        // DESCONTAR INVENTARIO

        inventarioPedidoService.descontar(
            pedido,
            empleado
        );

        // CONFIRMAR PAGO

        pago.setEmpleado(empleado);

        pago.setReferencia(
            normalizarOpcional(datos.referencia())
        );

        pago.setFechaPago(fechaActual());

        pago.setEstado(EstadoPago.Aprobado);

        pagoRepository.saveAndFlush(pago);

        // CONFIRMAR PEDIDO

        pedido.setEmpleado(empleado);

        pedido.setEstado(EstadoPedido.Confirmado);

        pedidoRepository.saveAndFlush(pedido);

        // REGISTRAR HISTORIALES

        registrarHistorialPago(

            pago,

            empleado.getUsuario(),

            EstadoPago.Pendiente,

            EstadoPago.Aprobado,

            normalizarOpcional(datos.observaciones())

        );

        registrarHistorialPedido(

            pedido,

            empleado.getUsuario(),

            EstadoPedido.Pendiente,

            EstadoPedido.Confirmado,

            "Pago presencial confirmado"

        );

        entityManager.refresh(pago);

        return convertirDTO(pago);

    }

    // RECHAZAR PAGO PRESENCIAL

    public PagoDTO rechazar(
            String correo,
            Integer idPago,
            ObservacionesPagoDTO datos
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            "pagos.confirmar_presencial"
        );

        Pago pago = obtenerPagoPedidoBloqueado(idPago);

        if (
            pago.getMetodo() != MetodoPago.Presencial ||
            pago.getEstado() != EstadoPago.Pendiente ||
            pago.getPedido().getEstado() != EstadoPedido.Pendiente
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pago no puede ser rechazado"
            );

        }

        pago.setEmpleado(empleado);

        pago.setEstado(EstadoPago.Rechazado);

        pagoRepository.saveAndFlush(pago);

        registrarHistorialPago(

            pago,

            empleado.getUsuario(),

            EstadoPago.Pendiente,

            EstadoPago.Rechazado,

            datos.observaciones().trim()

        );

        entityManager.refresh(pago);

        return convertirDTO(pago);

    }

    // CANCELAR PEDIDO

    public void cancelarPedido(
            String correo,
            Integer idPedido,
            ObservacionesPagoDTO datos
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            "pedidos.cancelar"
        );

        Pedido pedido = obtenerPedidoBloqueado(idPedido);

        EstadoPedido anterior = pedido.getEstado();

        if (anterior == EstadoPedido.Cancelado) {
            return;
        }

        if (
            anterior == EstadoPedido.Enviado ||
            anterior == EstadoPedido.Entregado
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pedido requiere un procedimiento de devolucion"
            );

        }

        List<Pago> pagos =
                pagoRepository
                    .findByPedido_IdPedidoOrderByFechaRegistroDesc(
                        idPedido
                    );

        // VALIDAR PAGOS ANTES DE CANCELAR

        for (Pago pago : pagos) {

            if (
                pago.getMetodo() == MetodoPago.PSE &&
                (
                    pago.getEstado() == EstadoPago.Pendiente ||
                    pago.getEstado() == EstadoPago.Aprobado
                )
            ) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El pago PSE requiere conciliacion con la pasarela"
                );

            }

        }

        // DEVOLVER EXISTENCIAS SI FUERON DESCONTADAS

        if (pedido.isStockDescontado()) {

            inventarioPedidoService.devolver(
                pedido,
                empleado
            );

        }

        // PROCESAR PAGOS ASOCIADOS

        for (Pago pago : pagos) {

            EstadoPago estadoAnterior = pago.getEstado();

            EstadoPago nuevoEstado;

            if (estadoAnterior == EstadoPago.Aprobado) {

                nuevoEstado = EstadoPago.Reembolso_pendiente;

            } else if (estadoAnterior == EstadoPago.Pendiente) {

                nuevoEstado = EstadoPago.Anulado;

            } else {

                continue;

            }

            pago.setEstado(nuevoEstado);

            pagoRepository.saveAndFlush(pago);

            registrarHistorialPago(

                pago,

                empleado.getUsuario(),

                estadoAnterior,

                nuevoEstado,

                datos.observaciones().trim()

            );

        }

        // CANCELAR PEDIDO

        pedido.setEstado(EstadoPedido.Cancelado);

        pedidoRepository.saveAndFlush(pedido);

        registrarHistorialPedido(

            pedido,

            empleado.getUsuario(),

            anterior,

            EstadoPedido.Cancelado,

            datos.observaciones().trim()

        );

    }

    // CONFIRMAR REEMBOLSO PRESENCIAL

    public PagoDTO confirmarReembolso(
            String correo,
            Integer idPago,
            ObservacionesPagoDTO datos
    ) {

        Empleado empleado = accesoService.obtenerEmpleado(
            correo,
            "pagos.reembolsar"
        );

        Pago pago = obtenerPagoPedidoBloqueado(idPago);

        if (
            pago.getMetodo() != MetodoPago.Presencial ||
            pago.getEstado() != EstadoPago.Reembolso_pendiente ||
            pago.getPedido().getEstado() != EstadoPedido.Cancelado
        ) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "El pago no admite este reembolso"
            );

        }

        pago.setEstado(EstadoPago.Reembolsado);

        pagoRepository.saveAndFlush(pago);

        registrarHistorialPago(

            pago,

            empleado.getUsuario(),

            EstadoPago.Reembolso_pendiente,

            EstadoPago.Reembolsado,

            datos.observaciones().trim()

        );

        entityManager.refresh(pago);

        return convertirDTO(pago);

    }

    // LISTAR PAGOS ADMINISTRATIVOS

    @Transactional(readOnly = true)
    public List<PagoDTO> listar(String correo) {

        accesoService.verificar(
            correo,
            "pagos.ver"
        );

        return pagoRepository
                .findAllByOrderByFechaRegistroDesc()
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR PAGO ADMINISTRATIVO

    @Transactional(readOnly = true)
    public PagoDTO consultar(
            String correo,
            Integer idPago
    ) {

        accesoService.verificar(
            correo,
            "pagos.ver"
        );

        Pago pago = pagoRepository.findById(idPago)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Pago no encontrado"
                    )
                );

        return convertirDTO(pago);

    }

    // LISTAR PAGOS DEL CLIENTE

    @Transactional(readOnly = true)
    public List<PagoDTO> listarPropios(String correo) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.ver"
        );

        return pagoRepository
                .findByPedido_Cliente_IdClienteOrderByFechaRegistroDesc(
                    cliente.getIdCliente()
                )
                .stream()
                .map(this::convertirDTO)
                .toList();

    }

    // CONSULTAR PAGO PROPIO

    @Transactional(readOnly = true)
    public PagoDTO consultarPropio(
            String correo,
            Integer idPago
    ) {

        Cliente cliente = accesoService.obtenerCliente(
            correo,
            "compras.ver"
        );

        Pago pago = pagoRepository
                .findByIdPagoAndPedido_Cliente_IdCliente(

                    idPago,

                    cliente.getIdCliente()

                )
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Pago no encontrado"
                    )
                );

        return convertirDTO(pago);

    }

    // BLOQUEAR PEDIDO

    private Pedido obtenerPedidoBloqueado(Integer idPedido) {

        Pedido pedido = entityManager.find(

            Pedido.class,

            idPedido,

            LockModeType.PESSIMISTIC_WRITE

        );

        if (pedido == null) {

            throw new RecursoNoEncontradoException(
                "Pedido no encontrado"
            );

        }

        return pedido;

    }

    // BLOQUEAR PEDIDO Y PAGO EN ORDEN

    private Pago obtenerPagoPedidoBloqueado(Integer idPago) {

        Pago registro = pagoRepository.findById(idPago)
                .orElseThrow(() ->
                    new RecursoNoEncontradoException(
                        "Pago no encontrado"
                    )
                );

        if (registro.getPedido() == null) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Este pago no corresponde a un pedido"
            );

        }

        obtenerPedidoBloqueado(
            registro.getPedido().getIdPedido()
        );

        entityManager.refresh(

            registro,

            LockModeType.PESSIMISTIC_WRITE

        );

        return registro;

    }

    // REGISTRAR HISTORIAL DEL PAGO

    private void registrarHistorialPago(

            Pago pago,

            Usuario usuario,

            EstadoPago anterior,

            EstadoPago nuevo,

            String observaciones
    ) {

        EstadoPagoConverter converter =
                new EstadoPagoConverter();

        HistorialPago historial = new HistorialPago();

        historial.setPago(pago);

        historial.setUsuario(usuario);

        historial.setEstadoAnterior(
            converter.convertToDatabaseColumn(anterior)
        );

        historial.setEstadoNuevo(
            converter.convertToDatabaseColumn(nuevo)
        );

        historial.setReferencia(
            pago.getReferencia()
        );

        historial.setObservaciones(observaciones);

        historialPagoRepository.saveAndFlush(historial);

    }

    // REGISTRAR HISTORIAL DEL PEDIDO

    private void registrarHistorialPedido(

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

    }

    // GENERAR CODIGO

    private String generarCodigo() {

        return "PAG-" + UUID.randomUUID()

                .toString()

                .replace("-", "")

                .toUpperCase(Locale.ROOT);

    }

    // FECHA LOCAL

    private LocalDateTime fechaActual() {

        return LocalDateTime.now(
            ZoneId.of("America/Bogota")
        );

    }

    // NORMALIZAR CAMPO OPCIONAL

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR A DTO

    private PagoDTO convertirDTO(Pago pago) {

        List<HistorialPagoDTO> historial =
                historialPagoRepository
                    .findByPago_IdPagoOrderByFechaAscIdHistorialAsc(
                        pago.getIdPago()
                    )
                    .stream()
                    .map(registro -> new HistorialPagoDTO(

                        registro.getEstadoAnterior(),

                        registro.getEstadoNuevo(),

                        registro.getFecha()

                    ))
                    .toList();

        return new PagoDTO(

            pago.getIdPago(),

            pago.getPedido() != null
                ? pago.getPedido().getIdPedido()
                : null,

            pago.getIdCita(),

            pago.getCodigo(),

            pago.getPedido() != null
                ? pago.getPedido().getCodigo()
                : null,

            pago.getMetodo(),

            pago.getMonto(),

            pago.getEstado(),

            pago.getReferencia(),

            pago.getProveedorPago(),

            pago.getFechaRegistro(),

            pago.getFechaPago(),

            pago.getFechaActualizacion(),

            historial

        );

    }

}