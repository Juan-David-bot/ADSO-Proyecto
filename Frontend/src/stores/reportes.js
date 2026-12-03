import { defineStore } from 'pinia'
import { computed } from 'vue'

import { useAdminAuthStore } from './adminAuth'
import { useCatalogoStore } from './catalogo'
import { useInventarioStore } from './inventario'
import { useVentasStore } from './ventas'
import { useVeterinariaStore } from './veterinaria'
import { useAdopcionesStore } from './adopciones'

export const useReportesStore = defineStore('reportes', () => {
    const auth = useAdminAuthStore()
    const catalogo = useCatalogoStore()
    const inventario = useInventarioStore()
    const ventas = useVentasStore()
    const veterinaria = useVeterinariaStore()
    const adopciones = useAdopcionesStore()

    const autorizado = computed(() =>
        auth.esAdministrador && auth.tienePermiso('reportes')
    )

    const indicadores = computed(() => {
        if (!autorizado.value) return []

        return [
            {
                titulo: 'Total cobrado',
                valor: ventas.totalCobrado,
                monetario: true,
                icono: 'ventas',
                clase: 'verde'
            },
            {
                titulo: 'Pedidos entregados',
                valor: ventas.pedidos.filter(
                    item => item.estado === 'Entregado'
                ).length,
                icono: 'pedidos',
                clase: 'azul'
            },
            {
                titulo: 'Valor del inventario',
                valor: inventario.valorInventario,
                monetario: true,
                icono: 'inventario',
                clase: 'morado'
            },
            {
                titulo: 'Adopciones finalizadas',
                valor: adopciones.solicitudesVisibles.filter(
                    item => item.estado === 'Finalizada'
                ).length,
                icono: 'adopciones',
                clase: 'naranja'
            }
        ]
    })

    const reportes = computed(() => {
        if (!autorizado.value) return []

        return [
            {
                id: 'ventas',
                nombre: 'Reporte de ventas',
                columnas: [
                    'Pedido',
                    'Cliente',
                    'Subtotal',
                    'Envío',
                    'Total',
                    'Estado',
                    'Pago'
                ],
                filas: ventas.pedidos.map(item => [
                    item.codigo,
                    item.cliente,
                    ventas.subtotalPedido(item),
                    item.envio,
                    ventas.totalPedido(item),
                    item.estado,
                    ventas.obtenerPago(item.id)?.estado || 'Sin registrar'
                ])
            },
            {
                id: 'pagos',
                nombre: 'Reporte de pagos',
                columnas: [
                    'Código',
                    'Pedido',
                    'Método',
                    'Valor',
                    'Estado',
                    'Referencia'
                ],
                filas: ventas.pagos.map(item => {
                    const pedido = ventas.obtenerPedido(item.idPedido)

                    return [
                        item.codigo,
                        pedido?.codigo || '',
                        item.metodo,
                        pedido ? ventas.totalPedido(pedido) : 0,
                        pedido?.estado === 'Cancelado' &&
                        item.estado !== 'Reembolsado'
                            ? 'Anulado'
                            : item.estado,
                        item.referencia || ''
                    ]
                })
            },
            {
                id: 'inventario',
                nombre: 'Reporte de inventario',
                columnas: [
                    'Código',
                    'Producto',
                    'Categoría',
                    'Stock',
                    'Stock mínimo',
                    'Costo unitario',
                    'Valor inventario',
                    'Estado'
                ],
                filas: catalogo.productos.map(item => [
                    item.codigo,
                    item.nombre,
                    catalogo.nombreCategoria(item.idCategoria),
                    item.stock,
                    item.stockMinimo,
                    item.costo,
                    item.stock * item.costo,
                    item.estado
                ])
            },
            {
                id: 'movimientos',
                nombre: 'Movimientos de inventario',
                columnas: [
                    'Código',
                    'Producto',
                    'Tipo',
                    'Cantidad',
                    'Stock anterior',
                    'Stock nuevo',
                    'Responsable',
                    'Fecha'
                ],
                filas: inventario.movimientos.map(item => [
                    item.codigo,
                    item.nombreProducto,
                    item.tipo,
                    item.cantidad,
                    item.stockAnterior,
                    item.stockNuevo,
                    item.empleado,
                    item.fecha
                ])
            },
            {
                id: 'empleados',
                nombre: 'Reporte de empleados',
                columnas: [
                    'ID',
                    'Nombre',
                    'Apellido',
                    'Rol',
                    'Estado',
                    'Fecha de registro'
                ],
                filas: auth.listadoEmpleados.map(item => [
                    item.id,
                    item.nombre,
                    item.apellido,
                    item.rol,
                    item.estado,
                    item.fechaRegistro
                ])
            },
            {
                id: 'veterinaria',
                nombre: 'Reporte veterinario',
                columnas: [
                    'Cita',
                    'Mascota',
                    'Servicio',
                    'Veterinario',
                    'Fecha',
                    'Hora',
                    'Estado'
                ],
                filas: veterinaria.citasVisibles.map(item => [
                    `CIT-${item.id}`,
                    veterinaria.obtenerMascota(item.idMascota)?.nombre || '',
                    veterinaria.obtenerServicio(item.idServicio)?.nombre || '',
                    veterinaria.nombreVeterinario(item.idEmpleado),
                    item.fecha,
                    item.hora,
                    item.estado
                ])
            },
            {
                id: 'mascotas',
                nombre: 'Reporte de mascotas',
                columnas: [
                    'ID',
                    'Nombre',
                    'Especie',
                    'Raza',
                    'Sexo',
                    'Propietario'
                ],
                filas: veterinaria.mascotasVisibles.map(item => [
                    item.id,
                    item.nombre,
                    item.especie,
                    item.raza,
                    item.sexo,
                    veterinaria.nombreCliente(item.idCliente)
                ])
            },
            {
                id: 'adopciones',
                nombre: 'Reporte de adopciones',
                columnas: [
                    'Solicitud',
                    'Mascota',
                    'Solicitante',
                    'Responsable',
                    'Fecha',
                    'Estado'
                ],
                filas: adopciones.solicitudesVisibles.map(item => [
                    `ADO-${item.id}`,
                    adopciones.obtenerMascota(item.idMascota)?.nombre || '',
                    adopciones.nombreCliente(item.idCliente),
                    adopciones.nombreEmpleado(item.idEmpleado),
                    item.fecha,
                    item.estado
                ])
            }
        ]
    })

    function escaparCSV(valor) {
        let texto = String(valor ?? '')

        // Evitar que Excel interprete textos como fórmulas
        if (
            typeof valor === 'string' &&
            /^[\s\uFEFF]*[=+\-@\t\r\n]/.test(texto)
        ) {
            texto = "'" + texto
        }

        return `"${texto.replace(/"/g, '""')}"`
    }

    function exportarCSV(id, busqueda = '') {
        if (!autorizado.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para exportar reportes.'
            }
        }

        const reporte = reportes.value.find(item => item.id === id)

        if (!reporte) {
            return {
                exito: false,
                mensaje: 'Reporte no encontrado.'
            }
        }

        const termino = String(busqueda).trim().toLowerCase()

        const filtradas = reporte.filas.filter(fila =>
            fila.join(' ').toLowerCase().includes(termino)
        )

        const contenido = [
            reporte.columnas,
            ...filtradas
        ].map(fila =>
            fila.map(escaparCSV).join(';')
        ).join('\r\n')

        const archivo = new Blob(
            ['\uFEFF', contenido],
            { type: 'text/csv;charset=utf-8;' }
        )

        const url = URL.createObjectURL(archivo)
        const enlace = document.createElement('a')

        enlace.href = url
        enlace.download = `PetZone-${id}-${Date.now()}.csv`

        document.body.appendChild(enlace)
        enlace.click()
        enlace.remove()

        setTimeout(() => URL.revokeObjectURL(url), 1000)

        return {
            exito: true,
            mensaje: 'Exportación del reporte iniciada.'
        }
    }

    return {
        autorizado,
        indicadores,
        reportes,
        exportarCSV
    }
})