
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

import {
    categoriasAdmin,
    productosAdmin
} from '../data/admin/catalogoAdmin'

import { useAdminAuthStore } from './adminAuth'

function normalizar(texto) {
    return String(texto ?? '')
        .normalize('NFD')
        .replace(/[\u0300-\u036f]/g, '')
        .trim()
        .toLowerCase()
}

function siguienteId(lista) {
    return Math.max(0, ...lista.map(item => item.id)) + 1
}

export const useCatalogoStore = defineStore('catalogo', () => {

    const adminAuth = useAdminAuthStore()

    const categorias = ref(
        categoriasAdmin.map(item => ({ ...item }))
    )

    const productos = ref(
        productosAdmin.map(item => ({ ...item }))
    )

    const puedeGestionar = computed(() => {
        return adminAuth.autenticado &&
            ['administrador', 'inventario'].includes(adminAuth.rol)
    })

    const categoriasActivas = computed(() => {
        return categorias.value.filter(
            item => item.estado === 'activo'
        )
    })

    function obtenerCategoria(id) {
        return categorias.value.find(
            item => item.id === Number(id)
        )
    }

    function nombreCategoria(id) {
        return obtenerCategoria(id)?.nombre || 'Sin categoría'
    }

    function cantidadProductos(idCategoria) {
        return productos.value.filter(
            item => item.idCategoria === Number(idCategoria)
        ).length
    }

    function guardarCategoria(datos, id = null) {

        if (!puedeGestionar.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para gestionar categorías.'
            }
        }

        const nombre = String(datos.nombre ?? '').trim()
        const descripcion = String(datos.descripcion ?? '').trim()

        if (!nombre || nombre.length > 80) {
            return {
                exito: false,
                mensaje: 'Ingresa un nombre de máximo 80 caracteres.'
            }
        }

        if (!descripcion || descripcion.length > 500) {
            return {
                exito: false,
                mensaje: 'Ingresa una descripción de máximo 500 caracteres.'
            }
        }

        const duplicada = categorias.value.some(
            item =>
                item.id !== id &&
                normalizar(item.nombre) === normalizar(nombre)
        )

        if (duplicada) {
            return {
                exito: false,
                mensaje: 'Ya existe una categoría con ese nombre.'
            }
        }

        if (id === null) {

            categorias.value.push({
                id: siguienteId(categorias.value),
                nombre,
                descripcion,
                estado: 'activo'
            })

        } else {

            const categoria = obtenerCategoria(id)

            if (!categoria) {
                return {
                    exito: false,
                    mensaje: 'La categoría no existe.'
                }
            }

            Object.assign(categoria, {
                nombre,
                descripcion
            })

        }

        return {
            exito: true,
            mensaje: id === null
                ? 'Categoría registrada correctamente.'
                : 'Categoría actualizada correctamente.'
        }
    }

    function cambiarEstadoCategoria(id) {

        if (!puedeGestionar.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para realizar esta acción.'
            }
        }

        const categoria = obtenerCategoria(id)

        if (!categoria) {
            return {
                exito: false,
                mensaje: 'La categoría no existe.'
            }
        }

        const tieneProductosActivos = productos.value.some(
            producto =>
                producto.idCategoria === categoria.id &&
                producto.estado === 'activo'
        )

        if (
            categoria.estado === 'activo' &&
            tieneProductosActivos
        ) {
            return {
                exito: false,
                mensaje: 'Primero debes inactivar o trasladar los productos activos de esta categoría.'
            }
        }

        categoria.estado = categoria.estado === 'activo'
            ? 'inactivo'
            : 'activo'

        return {
            exito: true,
            mensaje: `Categoría con estado ${categoria.estado}.`
        }
    }

    function validarProducto(datos, id = null) {

        const errores = {}

        const campos = [
            'codigo',
            'nombre',
            'marca',
            'descripcion',
            'especie',
            'idCategoria'
        ]

        campos.forEach(campo => {
            if (!String(datos[campo] ?? '').trim()) {
                errores[campo] = 'Este campo es obligatorio.'
            }
        })

        const categoria = obtenerCategoria(datos.idCategoria)

        if (!categoria || categoria.estado !== 'activo') {
            errores.idCategoria = 'Selecciona una categoría activa.'
        }

        if (!['Perro', 'Gato', 'Otros', 'Todas'].includes(datos.especie)) {
            errores.especie = 'Selecciona una especie válida.'
        }

        const codigoDuplicado = productos.value.some(
            item =>
                item.id !== id &&
                normalizar(item.codigo) === normalizar(datos.codigo)
        )

        if (codigoDuplicado) {
            errores.codigo = 'Este código ya está registrado.'
        }

        if (
            datos.precio === '' ||
            datos.precio == null ||
            !Number.isSafeInteger(Number(datos.precio)) ||
            Number(datos.precio) <= 0
        ) {
            errores.precio = 'Ingresa un precio entero mayor que cero.'
        }

        if (
            datos.costo === '' ||
            datos.costo == null ||
            !Number.isSafeInteger(Number(datos.costo)) ||
            Number(datos.costo) < 0
        ) {
            errores.costo = 'Ingresa un costo entero válido.'
        }

        if (
            datos.stockMinimo === '' ||
            datos.stockMinimo == null ||
            !Number.isSafeInteger(Number(datos.stockMinimo)) ||
            Number(datos.stockMinimo) < 0
        ) {
            errores.stockMinimo = 'Ingresa una cantidad entera válida.'
        }

        if (
            id === null &&
            (
                datos.stock === '' ||
                datos.stock == null ||
                !Number.isSafeInteger(Number(datos.stock)) ||
                Number(datos.stock) < 0
            )
        ) {
            errores.stock = 'Ingresa una cantidad entera válida.'
        }

        const limites = {
            codigo: 30,
            nombre: 120,
            marca: 80,
            descripcion: 1000
        }

        Object.entries(limites).forEach(([campo, limite]) => {
            if (String(datos[campo] ?? '').length > limite) {
                errores[campo] = `Máximo ${limite} caracteres.`
            }
        })

        return errores
    }

    function guardarProducto(datos, id = null) {

        if (!puedeGestionar.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para gestionar productos.'
            }
        }

        const errores = validarProducto(datos, id)

        if (Object.keys(errores).length) {
            return {
                exito: false,
                errores,
                mensaje: 'Revisa los campos del formulario.'
            }
        }

        const datosProducto = {
            codigo: datos.codigo.trim().toUpperCase(),
            nombre: datos.nombre.trim(),
            marca: datos.marca.trim(),
            idCategoria: Number(datos.idCategoria),
            especie: datos.especie,
            descripcion: datos.descripcion.trim(),
            precio: Number(datos.precio),
            costo: Number(datos.costo),
            stockMinimo: Number(datos.stockMinimo),
            imagen: datos.imagen || ''
        }

        if (id === null) {

            productos.value.push({
                id: siguienteId(productos.value),
                ...datosProducto,
                stock: Number(datos.stock),
                estado: 'activo'
            })

        } else {

            const producto = productos.value.find(
                item => item.id === id
            )

            if (!producto) {
                return {
                    exito: false,
                    mensaje: 'El producto no existe.'
                }
            }

            // Las existencias se modificarán desde Inventario.
            Object.assign(producto, datosProducto)

        }

        return {
            exito: true,
            mensaje: id === null
                ? 'Producto registrado correctamente.'
                : 'Producto actualizado correctamente.'
        }
    }

    function cambiarEstadoProducto(id) {

        if (!puedeGestionar.value) {
            return {
                exito: false,
                mensaje: 'No tienes permisos para realizar esta acción.'
            }
        }

        const producto = productos.value.find(
            item => item.id === id
        )

        if (!producto) {
            return {
                exito: false,
                mensaje: 'El producto no existe.'
            }
        }

        const categoria = obtenerCategoria(producto.idCategoria)

        if (
            producto.estado === 'inactivo' &&
            categoria?.estado !== 'activo'
        ) {
            return {
                exito: false,
                mensaje: 'Primero debes activar la categoría del producto.'
            }
        }

        producto.estado = producto.estado === 'activo'
            ? 'inactivo'
            : 'activo'

        return {
            exito: true,
            mensaje: `Producto con estado ${producto.estado}.`
        }
    }

    return {
        categorias,
        productos,
        categoriasActivas,
        puedeGestionar,
        obtenerCategoria,
        nombreCategoria,
        cantidadProductos,
        guardarCategoria,
        cambiarEstadoCategoria,
        guardarProducto,
        cambiarEstadoProducto
    }
})
