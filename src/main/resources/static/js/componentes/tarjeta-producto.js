/* Componente: tarjeta de producto (se usa en inicio y catálogo) */

// Prepara los datos de un producto para la plantilla tpl-producto-card
function datosTarjeta(p) {
  let categoria = get('categorias').find(function (c) { return c.id === p.categoria; });
  let marca = get('marcas').find(function (m) { return m.id === p.marca; });

  return {
    id: p.id,
    nombre: p.nombre,
    foto: fotosDe(p)[0],
    categoria: categoria ? categoria.nombre : 'Producto',
    marca: marca ? marca.nombre : '',
    precio: money(p.oferta || p.precio),
    precioViejo: money(p.precio),
    claseViejo: p.oferta ? '' : 'hidden',
    // Regla de negocio: sin stock el producto se muestra "Agotado" y no se puede comprar
    stock: Number(p.stock) > 0 ? 'Stock: ' + p.stock : 'Agotado',
    claseStock: Number(p.stock) > 0 ? 'muted' : 'agotado',
    textoBoton: Number(p.stock) > 0 ? 'Agregar al carrito' : 'Agotado',
    deshabilitado: Number(p.stock) > 0 ? '' : 'disabled'
  };
}

function productCard(p) {
  return plantilla('tpl-producto-card', datosTarjeta(p));
}
