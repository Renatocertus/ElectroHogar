/* Pedidos */

function renderCheckout() {
  let u = user();
  if (!u) return formPage('login');

  let cliente = get('clientes').find(function (c) { return c.usuario === u.id; });
  let direcciones = get('direcciones').filter(function (d) { return cliente && d.cliente === cliente.id; });

  let total = 0;
  lineasDelCarrito(u).forEach(function (l) {
    total += (l.producto.oferta || l.producto.precio) * l.cantidad;
  });

  return plantilla('tpl-checkout', {
    total: money(total),
    dni: u.dni || (cliente && cliente.dni) || '',
    telefono: u.telefono || '',
    direcciones: lista('tpl-opcion', direcciones, function (d) {
      return { valor: d.id, texto: d.distrito + ' - ' + d.direccion };
    }),
    metodos: lista('tpl-opcion', get('metodos'), function (m) {
      return { valor: m.id, texto: m.nombre + ' - ' + money(m.costo) };
    })
  });
}

async function checkoutSubmit(e) {
  e.preventDefault();
  let u = user();
  let datos = Object.fromEntries(new FormData(e.target));

  // 1. Buscar (o crear) el cliente
  let cliente = get('clientes').find(function (c) { return c.usuario === u.id; });
  if (!cliente) {
    cliente = { id: uid(), usuario: u.id, dni: '' };
    set('clientes', get('clientes').concat(cliente));
  }

  // 2. Validar carrito
  let lineas = lineasDelCarrito(u);
  if (!lineas.length) {
    toast('El carrito está vacío');
    return;
  }

  // 3. Dirección: la guardada o una nueva
  let idDireccion = Number(datos.direccion) || null;
  if (!idDireccion) {
    if (!datos.direccionNueva.trim() || !datos.distrito.trim()) {
      toast('Selecciona o escribe una dirección de entrega');
      return;
    }
    let nueva = {
      id: uid(),
      cliente: cliente.id,
      departamento: datos.departamento,
      provincia: datos.provincia,
      distrito: datos.distrito,
      direccion: datos.direccionNueva
    };
    set('direcciones', get('direcciones').concat(nueva));
    idDireccion = nueva.id;
  }

  // 4. Calcular totales
  let detalles = lineas.map(function (l) {
    return {
      id: uid(),
      producto: l.producto.id,
      nombre: l.producto.nombre,
      cantidad: l.cantidad,
      precio: l.producto.oferta || l.producto.precio
    };
  });

  let subtotal = 0;
  detalles.forEach(function (d) { subtotal += d.precio * d.cantidad; });

  let metodo = get('metodos').find(function (m) { return m.id === Number(datos.metodo); });
  let costoEnvio = metodo ? metodo.costo : 0;

  // 5. Registrar la venta en el servidor PRIMERO (la base de datos es la fuente de verdad).
  //    Solo si el servidor la aprueba se muestra "Compra exitosa".
  let direccionTexto = datos.direccionNueva && datos.direccionNueva.trim()
    ? datos.direccionNueva.trim() + (datos.distrito ? ', ' + datos.distrito : '')
    : textoDireccionGuardada(idDireccion);
  // Boleta (DNI) o Factura (RUC): en el servidor cada una es una subclase de Comprobante
  let esFactura = datos.tipoComprobante === 'FACTURA';
  if (esFactura) {
    if (!/^(10|20)\d{9}$/.test((datos.ruc || '').trim())) {
      toast('Ingresa un RUC válido de 11 dígitos (empieza con 10 o 20)');
      return;
    }
    if (!(datos.razonSocial || '').trim()) {
      toast('Ingresa la razón social para la factura');
      return;
    }
  }
  let boton = e.target.querySelector('button');
  if (boton) { boton.disabled = true; boton.textContent = 'Procesando pago...'; }

  let respuesta;
  try {
    respuesta = await API.procesarVenta({
      tipoDocumento: esFactura ? 'RUC' : 'DNI',
      numeroDocumento: esFactura ? datos.ruc.trim() : datos.dni,
      razonSocial: esFactura ? datos.razonSocial.trim() : null,
      nombres: u.nombres || 'Cliente',
      apellidos: u.apellidos || 'EFE',
      correo: u.correo || 'cliente@tienda.com',
      telefono: datos.telefono || u.telefono || '',
      direccion: direccionTexto,
      metodoEntrega: metodo ? metodo.nombre : 'Delivery',
      direccionEnvio: direccionTexto,
      costoEnvio: costoEnvio,
      items: detalles.map(function (d) { return { productoId: Number(d.producto), cantidad: Number(d.cantidad) }; }),
      tipoComprobante: esFactura ? 'FACTURA' : 'BOLETA'
    });
  } catch (err) {
    if (boton) { boton.disabled = false; boton.textContent = 'Confirmar compra (Pago Aprobado)'; }
    toast(mensajeDeError(err));
    return;
  }

  // Guardamos el DNI para la próxima compra
  cliente.dni = datos.dni;
  set('clientes', get('clientes').map(function (c) { return c.id === cliente.id ? cliente : c; }));

  // 7. Cerrar el carrito y borrar sus productos
  let carrito = carritoActivo(u);
  set('carritos', get('carritos').map(function (c) {
    if (c.id === carrito.id) c.estado = 'Convertido';
    return c;
  }));
  set('carritoDetalle', get('carritoDetalle').filter(function (d) { return d.carrito !== carrito.id; }));

  toast('¡Compra exitosa! Pedido ' + respuesta.codigo + (esFactura ? ' (factura)' : ' (boleta)') + ' ✅');

  // 8. Volver a leer el stock real desde la base de datos
  if (typeof sincronizarConBackend === 'function') {
    sincronizarConBackend();
  }

  go('pedidos');
}

// Muestra u oculta los campos de la factura
function cambiarTipoComprobante(tipo) {
  let caja = document.getElementById('datosFactura');
  if (caja) caja.classList.toggle('hidden', tipo !== 'FACTURA');
}

// Texto de una dirección guardada (para enviarla al servidor)
function textoDireccionGuardada(idDireccion) {
  let d = get('direcciones').find(function (x) { return x.id === idDireccion; });
  return d ? d.direccion + ', ' + d.distrito : 'Lima, Perú';
}

// Extrae el mensaje "error" que devuelve el servidor
function mensajeDeError(err) {
  let texto = String(err && err.message || '');
  let inicio = texto.indexOf('{');
  if (inicio >= 0) {
    try {
      let json = JSON.parse(texto.slice(inicio));
      if (json.error) return json.error;
    } catch (e) { /* no era JSON */ }
  }
  return 'No se pudo conectar con el servidor. Intenta de nuevo.';
}

// Pedidos leídos desde la base de datos
let pedidosCache = [];

function renderOrders() {
  let u = user();
  if (!u) {
    return plantilla('tpl-aviso', { mensaje: 'Inicia sesión para consultar tus pedidos.' });
  }
  cargarPedidos();
  return plantilla('tpl-pedidos', {
    titulo: esAdmin() ? 'Todos los pedidos' : 'Mis pedidos',
    filas: plantilla('tpl-fila-vacia', { columnas: 5, mensaje: 'Cargando pedidos...' })
  });
}

// El administrador ve todos los pedidos; el cliente solo los suyos (por su id de cliente)
async function cargarPedidos() {
  let u = user();
  if (!esAdmin() && !u.clienteId) {
    pintarPedidos([]);
    return;
  }
  let pedidos = await API.listarPedidos(esAdmin() ? null : u.clienteId);
  pedidosCache = pedidos || [];
  pintarPedidos(pedidosCache);
}

function pintarPedidos(pedidos) {
  let cuerpo = document.getElementById('pedidosBody');
  if (!cuerpo) return;
  cuerpo.innerHTML = pedidos.length
    ? lista('tpl-pedido-fila', pedidos, function (p) {
        let clase = (p.estado === 'PAGO APROBADO' || p.estado === 'ENTREGADO') ? 'green' : '';
        return { id: p.id, codigo: p.codigo, fecha: p.fechaEmision, total: money(p.total), estado: p.estado, claseEstado: clase };
      })
    : plantilla('tpl-fila-vacia', { columnas: 5, mensaje: 'Aún no tienes pedidos.' });
}

function showOrder(id) {
  let pedido = pedidosCache.find(function (p) { return p.id === id; });
  if (!pedido) return;
  let texto = pedido.codigo + '\nEstado: ' + pedido.estado + '\n\n';
  (pedido.items || []).forEach(function (d) {
    texto += d.producto + ' x' + d.cantidad + ' - ' + money(d.subtotal) + '\n';
  });
  texto += '\nEnvío: ' + money(pedido.costoEnvio);
  texto += '\nTotal: ' + money(pedido.total);
  alert(texto);
}
