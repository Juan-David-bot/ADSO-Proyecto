
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useCatalogoStore } from './catalogo'
import { useAdminAuthStore } from './adminAuth'

export const useInventarioStore = defineStore('inventario', () => {

    const catalogo = useCatalogoStore()
    const adminAuth = useAdminAuthStore()

    const movimientos = ref([])

    const puedeGestionar = computed(() =>
        adminAuth.autenticado &&
        adminAuth.tienePermiso('inventario')
    )

    const totalUnidades = computed(() =>
        catalogo.productos.reduce(
            (total, producto) => total + producto.stock, 0
        )
    )

    const productosStockBajo = computed(() =>
        catalogo.productos.filter(producto =>
            producto.estado === 'activo' &&
            producto.stock > 0 &&
            producto.stock <= producto.stockMinimo
        )
    )

    const productosAgotados = computed(() =>
        catalogo.productos.filter(producto =>
            producto.estado === 'activo' &&
            producto.stock === 0
        )
    )

    const valorInventario = computed(() =>
        catalogo.productos.reduce(
            (total, producto) =>
                total + producto.stock * producto.costo, 0
        )
    )

    const totalEntradas = computed(() =>
        movimientos.value
            .filter(item => item.tipo === 'Entrada')
            .reduce((total, item) => total + item.cantidad, 0)
    )

    const totalSalidas = computed(() =>
        movimientos.value
            .filter(item => item.tipo === 'Salida')
            .reduce((total, item) => total + item.cantidad, 0)
    )

    // Función interna para aplicar movimientos validados
    function aplicarMovimiento(
        producto,
        tipo,
        cantidad,
        motivo,
        observaciones,
        idPedido = null
    ) {

        const stockAnterior = producto.stock

        const stockNuevo = tipo === 'Entrada'
            ? stockAnterior + cantidad
            : stockAnterior - cantidad

        const id = Math.max(
            0,
            ...movimientos.value.map(item => item.id)
        ) + 1

        const movimiento = {
            id,
            codigo: `MOV-${String(id).padStart(4, '0')}`,
            idProducto: producto.id,
            codigoProducto: producto.codigo,
            nombreProducto: producto.nombre,
            tipo,
            cantidad,
            motivo,
            observaciones,
            stockAnterior,
            stockNuevo,
            idPedido,
            idEmpleado: adminAuth.usuario.id,
            empleado: adminAuth.nombreCompleto,
            fecha: new Date().toISOString()
        }

        producto.stock = stockNuevo
        movimientos.value.unshift(movimiento)

        return movimiento
    }

    // Movimientos manuales
    function registrarMovimiento(datos) {

        if (!puedeGestionar.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para gestionar inventario.'
            }
        }

        const producto = catalogo.productos.find(
            item => item.id === Number(datos.idProducto)
        )

        if (!producto) {
            return {
                exito: false,
                mensaje: 'Selecciona un producto válido.'
            }
        }

        if (!['Entrada', 'Salida'].includes(datos.tipo)) {
            return {
                exito: false,
                mensaje: 'Selecciona un tipo de movimiento válido.'
            }
        }

        const cantidad = Number(datos.cantidad)

        if (!Number.isSafeInteger(cantidad) || cantidad <= 0) {
            return {
                exito: false,
                mensaje: 'Ingresa una cantidad entera mayor que cero.'
            }
        }

        const motivo = String(datos.motivo ?? '').trim()

        const observaciones = String(
            datos.observaciones ?? ''
        ).trim()

        const motivosEntrada = [
            'Compra a proveedor',
            'Devolución de cliente',
            'Ajuste de inventario'
        ]

        const motivosSalida = [
            'Producto dañado',
            'Producto vencido',
            'Devolución a proveedor',
            'Ajuste de inventario'
        ]

        const motivosValidos = datos.tipo === 'Entrada'
            ? motivosEntrada
            : motivosSalida

        if (!motivosValidos.includes(motivo)) {
            return {
                exito: false,
                mensaje: 'Selecciona un motivo válido.'
            }
        }

        if (observaciones.length > 500) {
            return {
                exito: false,
                mensaje: 'Las observaciones no pueden superar 500 caracteres.'
            }
        }

        if (motivo === 'Ajuste de inventario' && !observaciones) {
            return {
                exito: false,
                mensaje: 'Explica el motivo del ajuste.'
            }
        }

        if (
            datos.tipo === 'Entrada' &&
            producto.estado !== 'activo'
        ) {
            return {
                exito: false,
                mensaje: 'No puedes ingresar mercancía a un producto inactivo.'
            }
        }

        if (
            datos.tipo === 'Salida' &&
            cantidad > producto.stock
        ) {
            return {
                exito: false,
                mensaje: `Stock insuficiente. Solo hay ${producto.stock} unidades disponibles.`
            }
        }

        const stockNuevo = datos.tipo === 'Entrada'
            ? producto.stock + cantidad
            : producto.stock - cantidad

        if (!Number.isSafeInteger(stockNuevo)) {
            return {
                exito: false,
                mensaje: 'La cantidad supera el límite permitido.'
            }
        }

        const movimiento = aplicarMovimiento(
            producto,
            datos.tipo,
            cantidad,
            motivo,
            observaciones
        )

        return {
            exito: true,
            mensaje: 'Movimiento registrado correctamente en la demostración.',
            movimiento
        }
    }

    // Movimientos automáticos de pedidos
    function registrarMovimientoPedido(pedido, tipo) {

        if (
            !adminAuth.tienePermiso('pedidos') ||
            !['Entrada', 'Salida'].includes(tipo)
        ) {
            return {
                exito: false,
                mensaje: 'Operación no autorizada.'
            }
        }

        if (
            !pedido ||
            !Number.isSafeInteger(pedido.id) ||
            !Array.isArray(pedido.detalles) ||
            !pedido.detalles.length
        ) {
            return {
                exito: false,
                mensaje: 'Pedido inválido.'
            }
        }

        const anteriores = movimientos.value.filter(
            item => item.idPedido === pedido.id
        )

        // Evitar descuentos o devoluciones duplicados
        if (anteriores.some(item => item.tipo === tipo)) {
            return {
                exito: false,
                mensaje: 'Este movimiento ya fue registrado.'
            }
        }

        const cantidades = new Map()

        for (const detalle of pedido.detalles) {

            const id = Number(detalle.idProducto)
            const cantidad = Number(detalle.cantidad)

            if (
                !Number.isSafeInteger(id) ||
                !Number.isSafeInteger(cantidad) ||
                cantidad <= 0
            ) {
                return {
                    exito: false,
                    mensaje: 'El pedido contiene cantidades inválidas.'
                }
            }

            cantidades.set(
                id,
                (cantidades.get(id) || 0) + cantidad
            )
        }

        // Una devolución debe coincidir con la salida original
        if (tipo === 'Entrada') {

            const salidas = anteriores.filter(
                item => item.tipo === 'Salida'
            )

            const coincide = salidas.length === cantidades.size &&
                salidas.every(item =>
                    cantidades.get(item.idProducto) === item.cantidad
                )

            if (!coincide) {
                return {
                    exito: false,
                    mensaje: 'No existe una salida compatible con la devolución.'
                }
            }
        }

        const operaciones = []

        // Validar todos los productos antes de modificar alguno
        for (const [id, cantidad] of cantidades) {

            const producto = catalogo.productos.find(
                item => item.id === id
            )

            if (!producto) {
                return {
                    exito: false,
                    mensaje: 'Un producto del pedido no existe.'
                }
            }

            if (!Number.isSafeInteger(cantidad)) {
                return {
                    exito: false,
                    mensaje: 'Cantidad fuera del límite permitido.'
                }
            }

            if (
                tipo === 'Salida' &&
                (
                    producto.estado !== 'activo' ||
                    catalogo.obtenerCategoria(producto.idCategoria)?.estado !== 'activo' ||
                    producto.stock < cantidad
                )
            ) {
                return {
                    exito: false,
                    mensaje: `Producto no disponible o stock insuficiente: ${producto.nombre}.`
                }
            }

            const nuevoStock = tipo === 'Entrada'
                ? producto.stock + cantidad
                : producto.stock - cantidad

            if (!Number.isSafeInteger(nuevoStock)) {
                return {
                    exito: false,
                    mensaje: 'La cantidad supera el límite permitido.'
                }
            }

            operaciones.push({ producto, cantidad })
        }

        // Aplicar después de validar el pedido completo
        for (const operacion of operaciones) {

            aplicarMovimiento(
                operacion.producto,
                tipo,
                operacion.cantidad,
                tipo === 'Salida'
                    ? 'Venta de producto'
                    : 'Cancelación de pedido',
                `Movimiento automático del pedido ${pedido.codigo}`,
                pedido.id
            )
        }

        return {
            exito: true,
            mensaje: 'Existencias actualizadas correctamente.'
        }
    }

    return {
        movimientos,
        puedeGestionar,
        totalUnidades,
        productosStockBajo,
        productosAgotados,
        valorInventario,
        totalEntradas,
        totalSalidas,
        registrarMovimiento,
        registrarMovimientoPedido
    }
})
