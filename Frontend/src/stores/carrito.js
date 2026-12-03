import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'

// Clave para guardar el carrito
const CLAVE_CARRITO = 'petzone_carrito'

// Recuperar los productos guardados
function cargarCarrito() {

    try {

        const datos = localStorage.getItem(CLAVE_CARRITO)

        if (!datos) {
            return []
        }

        const carrito = JSON.parse(datos)

        return Array.isArray(carrito) ? carrito : []

    } catch (error) {

        console.error('Error al recuperar el carrito:', error)

        return []

    }

}

export const useCarritoStore = defineStore('carrito', () => {

    // Estado del carrito

    const items = ref(cargarCarrito())

    // Total de unidades

    const totalProductos = computed(() => {

        return items.value.reduce(
            (total, item) => total + item.cantidad,
            0
        )

    })

    // Subtotal del carrito

    const subtotal = computed(() => {

        return items.value.reduce(
            (total, item) =>
                total + item.precio * item.cantidad,
            0
        )

    })

    // Comprobar si el carrito está vacío

    const carritoVacio = computed(() => {

        return items.value.length === 0

    })

    // Agregar un producto

    function agregarProducto(producto, cantidad = 1) {

        if (
            !producto ||
            !Number.isInteger(cantidad) ||
            cantidad < 1 ||
            producto.stock <= 0
        ) {

            return {
                exito: false,
                mensaje: 'Producto o cantidad no disponible.'
            }

        }

        const existente = items.value.find(
            item => item.id === producto.id
        )

        if (existente) {

            const nuevaCantidad =
                existente.cantidad + cantidad

            if (nuevaCantidad > producto.stock) {

                return {
                    exito: false,
                    mensaje: 'No hay suficientes unidades disponibles.'
                }

            }

            existente.cantidad = nuevaCantidad
            existente.stock = producto.stock

        } else {

            if (cantidad > producto.stock) {

                return {
                    exito: false,
                    mensaje: 'La cantidad supera el stock disponible.'
                }

            }

            items.value.push({

                id: producto.id,
                nombre: producto.nombre,
                imagen: producto.imagen,
                categoria: producto.categoria,
                marca: producto.marca,
                precio: producto.precio,
                stock: producto.stock,
                cantidad: cantidad

            })

        }

        return {
            exito: true,
            mensaje: 'Producto agregado al carrito.'
        }

    }

    // Aumentar cantidad

    function aumentarCantidad(id) {

        const item = items.value.find(
            producto => producto.id === id
        )

        if (item && item.cantidad < item.stock) {

            item.cantidad++

            return true

        }

        return false

    }

    // Disminuir cantidad

    function disminuirCantidad(id) {

        const item = items.value.find(
            producto => producto.id === id
        )

        if (item && item.cantidad > 1) {

            item.cantidad--

            return true

        }

        return false

    }

    // Eliminar un producto

    function eliminarProducto(id) {

        items.value = items.value.filter(
            item => item.id !== id
        )

    }

    // Vaciar todo el carrito

    function vaciarCarrito() {

        items.value = []

    }

    // Guardar automáticamente los cambios

    watch(
        items,
        (nuevosItems) => {

            try {

                localStorage.setItem(
                    CLAVE_CARRITO,
                    JSON.stringify(nuevosItems)
                )

            } catch (error) {

                console.error(
                    'Error al guardar el carrito:',
                    error
                )

            }

        },
        { deep: true }
    )

    // Compartir información y funciones

    return {

        items,
        totalProductos,
        subtotal,
        carritoVacio,
        agregarProducto,
        aumentarCantidad,
        disminuirCantidad,
        eliminarProducto,
        vaciarCarrito

    }

})
