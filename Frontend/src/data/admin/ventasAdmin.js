
export const pedidosAdmin = [
    {
        id: 1001,
        codigo: 'PED-1001',
        idCliente: 1,
        cliente: 'María García',
        correo: 'maria@example.com',
        fecha: '2026-12-03T13:00:00-05:00',
        direccion: 'Dirección ficticia, Cali',
        estado: 'Pendiente',
        stockDescontado: false,
        detalles: [
            {
                idProducto: 1,
                nombre: 'Alimento para perros adultos',
                cantidad: 2,
                precio: 85000
            },
            {
                idProducto: 5,
                nombre: 'Pelota de entretenimiento',
                cantidad: 1,
                precio: 18000
            }
        ],
        envio: 10000
    },
    {
        id: 1002,
        codigo: 'PED-1002',
        idCliente: 2,
        cliente: 'Carlos Rodríguez',
        correo: 'carlos@example.com',
        fecha: '2026-12-03T14:00:00-05:00',
        direccion: 'Dirección ficticia, Yumbo',
        estado: 'Pendiente',
        stockDescontado: false,
        detalles: [
            {
                idProducto: 2,
                nombre: 'Alimento para gatos',
                cantidad: 1,
                precio: 65000
            },
            {
                idProducto: 4,
                nombre: 'Arena sanitaria',
                cantidad: 1,
                precio: 35000
            }
        ],
        envio: 12000
    },
    {
        id: 1003,
        codigo: 'PED-1003',
        idCliente: 3,
        cliente: 'Laura Martínez',
        correo: 'laura@example.com',
        fecha: '2026-12-03T15:00:00-05:00',
        direccion: 'Dirección ficticia, Palmira',
        estado: 'Pendiente',
        stockDescontado: false,
        detalles: [
            {
                idProducto: 5,
                nombre: 'Pelota de entretenimiento',
                cantidad: 3,
                precio: 18000
            }
        ],
        envio: 15000
    }
]

export const pagosAdmin = [
    {
        id: 1,
        codigo: 'PAG-0001',
        idPedido: 1001,
        metodo: 'PSE',
        estado: 'Pendiente',
        referencia: '',
        fecha: null
    },
    {
        id: 2,
        codigo: 'PAG-0002',
        idPedido: 1002,
        metodo: 'Presencial',
        estado: 'Pendiente',
        referencia: '',
        fecha: null
    },
    {
        id: 3,
        codigo: 'PAG-0003',
        idPedido: 1003,
        metodo: 'PSE',
        estado: 'Pendiente',
        referencia: '',
        fecha: null
    }
]