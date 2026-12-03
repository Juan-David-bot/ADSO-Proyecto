
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

import { useCatalogoStore } from './catalogo'
import { useAdminAuthStore } from './adminAuth'

export const useInventarioStore = defineStore('inventario', () => {

    const catalogo = useCatalogoStore()
    const adminAuth = useAdminAuthStore()

    // Historial de movimientos de la sesión actual
    const movimientos = ref([])

    // Permisos
    const puedeGestionar = computed(() => {
        return adminAuth.autenticado &&
            adminAuth.tienePermiso('inventario')
    })

    // Estadísticas
    const totalUnidades = computed(() => {
        return catalogo.productos.reduce(
            (total, producto) => total + producto.stock,
            0
        )
    })

    const productosStockBajo = computed(() => {
        return catalogo.productos.filter(
            producto =>
                producto.estado === 'activo' &&
                producto.stock > 0 &&
                producto.stock <= producto.stockMinimo
        )
    })

    const productosAgotados = computed(() => {
        return catalogo.productos.filter(
            producto =>
                producto.estado === 'activo' &&
                producto.stock === 0
        )
    })

    const valorInventario = computed(() => {
        return catalogo.productos.reduce(
            (total, producto) =>
                total + producto.stock * producto.costo,
            0
        )
    })

    const totalEntradas = computed(() => {
        return movimientos.value
            .filter(item => item.tipo === 'Entrada')
            .reduce(
                (total, item) => total + item.cantidad,
                0
            )
    })

    const totalSalidas = computed(() => {
        return movimientos.value
            .filter(item => item.tipo === 'Salida')
            .reduce(
                (total, item) => total + item.cantidad,
                0
            )
    })

    // Registrar movimiento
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

        if (
            !Number.isSafeInteger(cantidad) ||
            cantidad <= 0
        ) {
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

        if (
            motivo === 'Ajuste de inventario' &&
            !observaciones
        ) {
            return {
                exito: false,
                mensaje: 'Explica el motivo del ajuste de inventario.'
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

        const stockAnterior = producto.stock

        const stockNuevo = datos.tipo === 'Entrada'
            ? stockAnterior + cantidad
            : stockAnterior - cantidad

        if (!Number.isSafeInteger(stockNuevo)) {
            return {
                exito: false,
                mensaje: 'La cantidad supera el límite permitido.'
            }
        }

        const id = Math.max(
            0,
            ...movimientos.value.map(item => item.id)
        ) + 1

        // Registrar el movimiento
        const movimiento = {
            id,
            codigo: `MOV-${String(id).padStart(4, '0')}`,
            idProducto: producto.id,
            codigoProducto: producto.codigo,
            nombreProducto: producto.nombre,
            tipo: datos.tipo,
            cantidad,
            motivo,
            observaciones,
            stockAnterior,
            stockNuevo,
            idEmpleado: adminAuth.usuario.id,
            empleado: adminAuth.nombreCompleto,
            fecha: new Date().toISOString()
        }

        // Actualizar las existencias del catálogo
        producto.stock = stockNuevo

        movimientos.value.unshift(movimiento)

        return {
            exito: true,
            mensaje: 'Movimiento registrado correctamente en la demostración.',
            movimiento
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
        registrarMovimiento
    }

})
