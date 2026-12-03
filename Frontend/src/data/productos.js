
import royalCanin from '../assets/img/productos/royal-canin.png'
import proPlan from '../assets/img/productos/pro-plan.png'
import camaMascota from '../assets/img/productos/cama-mascota.png'
import juguetePerro from '../assets/img/productos/juguete-perro.png'

export const productos = [
    {
        id: 1,
        nombre: 'Alimento premium para perros',
        descripcion: 'Alimento pensado para la nutrición diaria de tu perro.',
        categoria: 'Alimentos',
        mascota: 'Perros',
        marca: 'PetZone',
        precio: 89900,
        precioAnterior: 105000,
        descuento: 14,
        calificacion: 5,
        stock: 25,
        destacado: true,
        imagen: royalCanin
    },
    {
        id: 2,
        nombre: 'Alimento premium para gatos',
        descripcion: 'Alimento para el cuidado y bienestar de tu gato.',
        categoria: 'Alimentos',
        mascota: 'Gatos',
        marca: 'PetZone',
        precio: 65900,
        precioAnterior: null,
        descuento: 0,
        calificacion: 5,
        stock: 30,
        destacado: true,
        imagen: proPlan
    },
    {
        id: 3,
        nombre: 'Cama confortable para mascotas',
        descripcion: 'Cama suave y cómoda para el descanso de tu mascota.',
        categoria: 'Accesorios',
        mascota: 'Ambos',
        marca: 'PetZone',
        precio: 79900,
        precioAnterior: null,
        descuento: 0,
        calificacion: 4,
        stock: 15,
        destacado: true,
        imagen: camaMascota
    },
    {
        id: 4,
        nombre: 'Juguete interactivo para perros',
        descripcion: 'Juguete diseñado para la diversión de tu perro.',
        categoria: 'Juguetes',
        mascota: 'Perros',
        marca: 'PetZone',
        precio: 24900,
        precioAnterior: null,
        descuento: 0,
        calificacion: 5,
        stock: 40,
        destacado: true,
        imagen: juguetePerro
    }
]
