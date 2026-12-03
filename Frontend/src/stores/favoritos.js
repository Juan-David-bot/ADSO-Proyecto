
import { defineStore } from 'pinia'
import { ref, computed, watch } from 'vue'
import { productos } from '../data/productos.js'

// Clave de almacenamiento local
const CLAVE_FAVORITOS = 'petzone_favoritos'

// Recuperar los favoritos guardados
function cargarFavoritos() {

    try {

        const datos = localStorage.getItem(CLAVE_FAVORITOS)

        if (!datos) {
            return []
        }

        const favoritos = JSON.parse(datos)

        if (!Array.isArray(favoritos)) {
            return []
        }

        // Conservar únicamente identificadores válidos
        return [...new Set(favoritos)].filter(id =>
            productos.some(producto => producto.id === id)
        )

    } catch (error) {

        console.error(
            'Error al recuperar los favoritos:',
            error
        )

        return []

    }

}

// Crear el Store de favoritos
export const useFavoritosStore = defineStore('favoritos', () => {

    // Identificadores de productos favoritos
    const idsFavoritos = ref(cargarFavoritos())

    // Obtener la información completa de los productos
    const productosFavoritos = computed(() => {

        return productos.filter(producto =>
            idsFavoritos.value.includes(producto.id)
        )

    })

    // Cantidad de productos favoritos
    const totalFavoritos = computed(() => {

        return productosFavoritos.value.length

    })

    // Comprobar si la lista está vacía
    const favoritosVacios = computed(() => {

        return totalFavoritos.value === 0

    })

    // Comprobar si un producto es favorito
    function esFavorito(id) {

        return idsFavoritos.value.includes(id)

    }

    // Agregar un producto a favoritos
    function agregarFavorito(id) {

        const existe = productos.some(
            producto => producto.id === id
        )

        if (!existe || esFavorito(id)) {
            return false
        }

        idsFavoritos.value.push(id)

        return true

    }

    // Eliminar un producto de favoritos
    function eliminarFavorito(id) {

        idsFavoritos.value = idsFavoritos.value.filter(
            favoritoId => favoritoId !== id
        )

    }

    // Agregar o quitar un producto
    function alternarFavorito(id) {

        if (esFavorito(id)) {

            eliminarFavorito(id)

            return false

        }

        return agregarFavorito(id)

    }

    // Eliminar todos los favoritos
    function limpiarFavoritos() {

        idsFavoritos.value = []

    }

    // Guardar los cambios automáticamente
    watch(
        idsFavoritos,
        (nuevosFavoritos) => {

            try {

                localStorage.setItem(
                    CLAVE_FAVORITOS,
                    JSON.stringify(nuevosFavoritos)
                )

            } catch (error) {

                console.error(
                    'Error al guardar los favoritos:',
                    error
                )

            }

        },
        { deep: true }
    )

    // Compartir variables y funciones
    return {

        idsFavoritos,
        productosFavoritos,
        totalFavoritos,
        favoritosVacios,
        esFavorito,
        agregarFavorito,
        eliminarFavorito,
        alternarFavorito,
        limpiarFavoritos

    }

})
