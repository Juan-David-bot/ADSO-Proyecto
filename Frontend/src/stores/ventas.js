
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

import {
    pedidosAdmin,
    pagosAdmin
} from '../data/admin/ventasAdmin'

import { useAdminAuthStore } from './adminAuth'
import { useInventarioStore } from './inventario'

export const useVentasStore = defineStore('ventas', () => {

    const adminAuth = useAdminAuthStore()
    const inventario = useInventarioStore()

    const pedidos = ref(
        pedidosAdmin.map(pedido => ({
            ...pedido,
            detalles: pedido.detalles.map(item => ({ ...item })),
            historial: [{
                estado: pedido.estado,
                fecha: pedido.fecha,
                responsable: 'Sistema demo'
            }]
        }))
    )

    const pagos = ref(
        pagosAdmin.map(pago => ({
            ...pago,
            responsable: '',
            historial: []
        }))
    )

    function obtenerPedido(id) {
        return pedidos.value.find(item => item.id === Number(id))
    }

    function obtenerPago(idPedido) {
        return pagos.value.find(
            item => item.idPedido === Number(idPedido)
        )
    }

    function subtotalPedido(pedido) {
        return pedido.detalles.reduce(
            (total, item) => total + item.precio * item.cantidad,
            0
        )
    }

    function totalPedido(pedido) {
        return subtotalPedido(pedido) + pedido.envio
    }

    const totalCobrado = computed(() =>
        pagos.value
            .filter(pago => pago.estado === 'Aprobado')
            .reduce((total, pago) => {
                const pedido = obtenerPedido(pago.idPedido)
                return total + (pedido ? totalPedido(pedido) : 0)
            }, 0)
    )

    function registrarEstadoPedido(pedido, estado) {

        pedido.estado = estado

        pedido.historial.push({
            estado,
            fecha: new Date().toISOString(),
            responsable: adminAuth.nombreCompleto
        })
    }

    function registrarEstadoPago(pago, estado) {

        pago.estado = estado
        pago.fecha = new Date().toISOString()
        pago.responsable = adminAuth.nombreCompleto

        pago.historial.push({
            estado,
            fecha: pago.fecha,
            responsable: pago.responsable,
            referencia: pago.referencia
        })
    }

    function accionesPedido(pedido) {

        if (!adminAuth.tienePermiso('pedidos')) {
            return []
        }

        const pago = obtenerPago(pedido.id)

        switch (pedido.estado) {

            case 'Pendiente':
                return ['Confirmado', 'Cancelado']

            case 'Confirmado':
                return ['En preparación', 'Cancelado']

            case 'En preparación':
                return pago?.estado === 'Aprobado'
                    ? ['Enviado', 'Cancelado']
                    : ['Cancelado']

            case 'Enviado':
                return ['Entregado']

            default:
                return []
        }
    }

    function cambiarEstadoPedido(id, nuevoEstado) {

        if (!adminAuth.tienePermiso('pedidos')) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para gestionar pedidos.'
            }
        }

        const pedido = obtenerPedido(id)

        if (
            !pedido ||
            !accionesPedido(pedido).includes(nuevoEstado)
        ) {
            return {
                exito: false,
                mensaje: 'El cambio de estado no está permitido.'
            }
        }

        const pago = obtenerPago(id)

        // Confirmación: descontar existencias una sola vez
        if (nuevoEstado === 'Confirmado') {

            if (pedido.stockDescontado) {
                return {
                    exito: false,
                    mensaje: 'Las existencias ya fueron descontadas.'
                }
            }

            const resultado = inventario.registrarMovimientoPedido(
                pedido,
                'Salida'
            )

            if (!resultado.exito) {
                return resultado
            }

            pedido.stockDescontado = true
        }

        // Cancelación: devolver existencias si corresponde
        if (nuevoEstado === 'Cancelado') {

            if (pedido.stockDescontado) {

                const resultado =
                    inventario.registrarMovimientoPedido(
                        pedido,
                        'Entrada'
                    )

                if (!resultado.exito) {
                    return resultado
                }

                pedido.stockDescontado = false
            }

            // Reembolso exclusivamente de demostración
            if (pago?.estado === 'Aprobado') {
                registrarEstadoPago(pago, 'Reembolsado')
            }
        }

        registrarEstadoPedido(pedido, nuevoEstado)

        return {
            exito: true,
            mensaje: `Pedido actualizado a ${nuevoEstado}.`
        }
    }

    function accionesPago(pago) {

        if (!adminAuth.tienePermiso('pagos')) {
            return []
        }

        const pedido = obtenerPedido(pago.idPedido)

        if (
            !pedido ||
            pedido.estado === 'Cancelado' ||
            pedido.estado === 'Entregado'
        ) {
            return []
        }

        if (pago.estado === 'Pendiente') {
            return ['Aprobado', 'Rechazado']
        }

        if (pago.estado === 'Rechazado') {
            return ['Pendiente']
        }

        return []
    }

    function cambiarEstadoPago(id, nuevoEstado) {

        if (!adminAuth.tienePermiso('pagos')) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para gestionar pagos.'
            }
        }

        const pago = pagos.value.find(item => item.id === id)

        if (
            !pago ||
            !accionesPago(pago).includes(nuevoEstado)
        ) {
            return {
                exito: false,
                mensaje: 'El cambio de estado no está permitido.'
            }
        }

        pago.referencia = nuevoEstado === 'Aprobado'
            ? `DEMO-${pago.id}-${Date.now()}`
            : ''

        registrarEstadoPago(pago, nuevoEstado)

        return {
            exito: true,
            mensaje: `Pago actualizado a ${nuevoEstado} en la demostración.`
        }
    }

    return {
        pedidos,
        pagos,
        totalCobrado,
        obtenerPedido,
        obtenerPago,
        subtotalPedido,
        totalPedido,
        accionesPedido,
        cambiarEstadoPedido,
        accionesPago,
        cambiarEstadoPago
    }
})