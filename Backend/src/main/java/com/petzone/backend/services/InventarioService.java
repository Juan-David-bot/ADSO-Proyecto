package com.petzone.backend.services;

import java.util.List;
import java.util.UUID;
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
import com.petzone.backend.enums.*;
import com.petzone.backend.repositories.*;

import com.petzone.backend.exceptions.RecursoNoEncontradoException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final ProductoRepository productoRepository;

    private final MovimientoInventarioRepository
            movimientoInventarioRepository;

    private final UsuarioRepository usuarioRepository;

    private final EmpleadoRepository empleadoRepository;

    private final RolPermisoRepository rolPermisoRepository;

    private final EntityManager entityManager;

    // LISTAR INVENTARIO

    @Transactional(readOnly = true)
    public List<InventarioDTO> listar(String correo) {

        verificarPermiso(
            correo,
            "inventario.ver"
        );

        return productoRepository
                .findAllByOrderByNombreAsc()
                .stream()
                .map(this::convertirInventarioDTO)
                .toList();

    }

    // LISTAR ALERTAS DE STOCK BAJO

    @Transactional(readOnly = true)
    public List<InventarioDTO> listarAlertas(
            String correo
    ) {

        verificarPermiso(
            correo,
            "inventario.ver"
        );

        return productoRepository
                .listarStockBajo(EstadoRegistro.activo)
                .stream()
                .map(this::convertirInventarioDTO)
                .toList();

    }

    // LISTAR MOVIMIENTOS

    @Transactional(readOnly = true)
    public List<MovimientoInventarioDTO> listarMovimientos(
            String correo
    ) {

        verificarPermiso(
            correo,
            "inventario.ver"
        );

        return movimientoInventarioRepository
                .findAllByOrderByFechaDescIdMovimientoDesc()
                .stream()
                .map(this::convertirMovimientoDTO)
                .toList();

    }

    // CONSULTAR MOVIMIENTO

    @Transactional(readOnly = true)
    public MovimientoInventarioDTO consultarMovimiento(
            String correo,
            Integer id
    ) {

        verificarPermiso(
            correo,
            "inventario.ver"
        );

        MovimientoInventario movimiento =
                movimientoInventarioRepository
                    .findById(id)
                    .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                            "Movimiento no encontrado"
                        )
                    );

        return convertirMovimientoDTO(movimiento);

    }

    // REGISTRAR ENTRADA

    @Transactional
    public MovimientoInventarioDTO registrarEntrada(
            String correo,
            RegistrarMovimientoDTO datos
    ) {

        Usuario usuario = verificarPermiso(
            correo,
            "inventario.entrada"
        );

        Empleado empleado = obtenerEmpleado(usuario);

        return registrarMovimiento(

            empleado,

            datos,

            TipoMovimientoInventario.Entrada

        );

    }

    // REGISTRAR SALIDA

    @Transactional
    public MovimientoInventarioDTO registrarSalida(
            String correo,
            RegistrarMovimientoDTO datos
    ) {

        Usuario usuario = verificarPermiso(
            correo,
            "inventario.salida"
        );

        Empleado empleado = obtenerEmpleado(usuario);

        return registrarMovimiento(

            empleado,

            datos,

            TipoMovimientoInventario.Salida

        );

    }

    // REGISTRAR MOVIMIENTO DE INVENTARIO

    private MovimientoInventarioDTO registrarMovimiento(

            Empleado empleado,

            RegistrarMovimientoDTO datos,

            TipoMovimientoInventario tipo
    ) {

        if (datos.cantidad() == null ||
                datos.cantidad() <= 0) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La cantidad debe ser mayor que cero"
            );

        }

        // BLOQUEAR PRODUCTO

        Producto producto = entityManager.find(

            Producto.class,

            datos.idProducto(),

            LockModeType.PESSIMISTIC_WRITE

        );

        if (producto == null) {

            throw new RecursoNoEncontradoException(
                "Producto no encontrado"
            );

        }

        // VALIDAR ESTADO PARA ENTRADAS

        if (
            tipo == TipoMovimientoInventario.Entrada &&
            producto.getEstado() != EstadoRegistro.activo
        ) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No puedes registrar entradas de un producto inactivo"
            );

        }

        int stockAnterior = producto.getStock();

        int cantidad = datos.cantidad();

        int stockNuevo;

        // CALCULAR NUEVO STOCK

        if (tipo == TipoMovimientoInventario.Entrada) {

            try {

                stockNuevo = Math.addExact(
                    stockAnterior,
                    cantidad
                );

            } catch (ArithmeticException exception) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La cantidad supera el limite de existencias"
                );

            }

        } else {

            if (cantidad > stockAnterior) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Stock insuficiente para realizar la salida"
                );

            }

            stockNuevo = stockAnterior - cantidad;

        }

        // CREAR MOVIMIENTO

        MovimientoInventario movimiento =
                new MovimientoInventario();

        movimiento.setProducto(producto);

        movimiento.setEmpleado(empleado);

        movimiento.setIdPedido(null);

        movimiento.setCodigo(
            generarCodigo(tipo)
        );

        movimiento.setTipo(tipo);

        movimiento.setCantidad(cantidad);

        movimiento.setMotivo(
            datos.motivo().trim()
        );

        movimiento.setObservaciones(
            normalizarOpcional(datos.observaciones())
        );

        movimiento.setStockAnterior(stockAnterior);

        movimiento.setStockNuevo(stockNuevo);

        // ACTUALIZAR STOCK DEL PRODUCTO

        producto.setStock(stockNuevo);

        productoRepository.saveAndFlush(producto);

        // GUARDAR MOVIMIENTO

        movimientoInventarioRepository
                .saveAndFlush(movimiento);

        entityManager.refresh(movimiento);

        return convertirMovimientoDTO(movimiento);

    }

    // GENERAR CODIGO UNICO

    private String generarCodigo(
            TipoMovimientoInventario tipo
    ) {

        String prefijo =
                tipo == TipoMovimientoInventario.Entrada
                    ? "ENT-"
                    : "SAL-";

        String identificador = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        return prefijo + identificador;

    }

    // OBTENER EMPLEADO RESPONSABLE

    private Empleado obtenerEmpleado(
            Usuario usuario
    ) {

        return empleadoRepository
                .findByUsuario_IdUsuario(
                    usuario.getIdUsuario()
                )
                .orElseThrow(() ->
                    new AccessDeniedException(
                        "Debes tener un perfil de empleado para registrar movimientos"
                    )
                );

    }

    // VERIFICAR PERMISOS VIGENTES

    private Usuario verificarPermiso(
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

        return usuario;

    }

    // DETERMINAR ESTADO DEL INVENTARIO

    private String obtenerEstadoInventario(
            Producto producto
    ) {

        if (producto.getStock() == 0) {

            return "Agotado";

        }

        if (producto.getStock()
                <= producto.getStockMinimo()) {

            return "Stock bajo";

        }

        return "Disponible";

    }

    // NORMALIZAR CAMPOS OPCIONALES

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {

            return null;

        }

        return valor.trim();

    }

    // CONVERTIR INVENTARIO A DTO

    private InventarioDTO convertirInventarioDTO(
            Producto producto
    ) {

        return new InventarioDTO(

            producto.getIdProducto(),

            producto.getCodigo(),

            producto.getNombre(),

            producto.getCategoria().getNombre(),

            producto.getMarca(),

            producto.getStock(),

            producto.getStockMinimo(),

            producto.getImagen(),

            obtenerEstadoInventario(producto),

            producto.getEstado()

        );

    }

    // CONVERTIR MOVIMIENTO A DTO

    private MovimientoInventarioDTO convertirMovimientoDTO(
            MovimientoInventario movimiento
    ) {

        Producto producto = movimiento.getProducto();

        Empleado empleado = movimiento.getEmpleado();

        Usuario usuario = empleado.getUsuario();

        String nombreEmpleado =
                usuario.getNombre()
                + " "
                + usuario.getApellido();

        return new MovimientoInventarioDTO(

            movimiento.getIdMovimiento(),

            movimiento.getCodigo(),

            producto.getIdProducto(),

            producto.getCodigo(),

            producto.getNombre(),

            empleado.getIdEmpleado(),

            nombreEmpleado,

            movimiento.getIdPedido(),

            movimiento.getTipo(),

            movimiento.getCantidad(),

            movimiento.getMotivo(),

            movimiento.getObservaciones(),

            movimiento.getStockAnterior(),

            movimiento.getStockNuevo(),

            movimiento.getFecha()

        );

    }

}