
export const categoriasAdmin = [
    {
        id: 1,
        nombre: 'Alimentación',
        descripcion: 'Alimentos y suplementos para mascotas.',
        estado: 'activo'
    },
    {
        id: 2,
        nombre: 'Accesorios',
        descripcion: 'Collares, correas y accesorios para mascotas.',
        estado: 'activo'
    },
    {
        id: 3,
        nombre: 'Higiene y cuidado',
        descripcion: 'Productos para la limpieza y el bienestar animal.',
        estado: 'activo'
    },
    {
        id: 4,
        nombre: 'Juguetes',
        descripcion: 'Productos de entretenimiento para mascotas.',
        estado: 'activo'
    }
]

export const productosAdmin = [
    {
        id: 1,
        codigo: 'PZ-001',
        nombre: 'Alimento para perros adultos',
        marca: 'PetZone Demo',
        idCategoria: 1,
        especie: 'Perro',
        descripcion: 'Alimento balanceado para perros adultos.',
        precio: 85000,
        costo: 60000,
        stock: 25,
        stockMinimo: 5,
        imagen: '',
        estado: 'activo'
    },
    {
        id: 2,
        codigo: 'PZ-002',
        nombre: 'Alimento para gatos',
        marca: 'PetZone Demo',
        idCategoria: 1,
        especie: 'Gato',
        descripcion: 'Alimento seco para gatos adultos.',
        precio: 65000,
        costo: 42000,
        stock: 3,
        stockMinimo: 5,
        imagen: '',
        estado: 'activo'
    },
    {
        id: 3,
        codigo: 'PZ-003',
        nombre: 'Collar ajustable',
        marca: 'PetZone Demo',
        idCategoria: 2,
        especie: 'Perro',
        descripcion: 'Collar ajustable y resistente.',
        precio: 25000,
        costo: 15000,
        stock: 0,
        stockMinimo: 5,
        imagen: '',
        estado: 'activo'
    },
    {
        id: 4,
        codigo: 'PZ-004',
        nombre: 'Arena sanitaria',
        marca: 'PetZone Demo',
        idCategoria: 3,
        especie: 'Gato',
        descripcion: 'Arena sanitaria para el cuidado diario.',
        precio: 35000,
        costo: 22000,
        stock: 2,
        stockMinimo: 5,
        imagen: '',
        estado: 'activo'
    },
    {
        id: 5,
        codigo: 'PZ-005',
        nombre: 'Pelota de entretenimiento',
        marca: 'PetZone Demo',
        idCategoria: 4,
        especie: 'Perro',
        descripcion: 'Juguete para actividades y entretenimiento.',
        precio: 18000,
        costo: 9000,
        stock: 15,
        stockMinimo: 4,
        imagen: '',
        estado: 'activo'
    }
]
