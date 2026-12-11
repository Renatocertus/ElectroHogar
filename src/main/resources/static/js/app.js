/* Función render y arranque */

function render() {
  updateHeader();
  let app = $('#app');

  if (currentPage === 'inicio') {
    app.innerHTML = renderHome();

  } else if (currentPage === 'catalogo') {
    app.innerHTML = renderCatalogPage();
    renderCatalog();

  } else if (currentPage === 'producto') {
    app.innerHTML = renderProductPage();

  } else if (currentPage === 'registro') {
    window.location.href = '/registro';

  } else if (currentPage === 'login') {
    app.innerHTML = formPage();
    $('#authForm').onsubmit = authSubmit;

  } else if (currentPage === 'carrito') {
    app.innerHTML = renderCart();

  } else if (currentPage === 'checkout') {
    app.innerHTML = renderCheckout();
    let form = $('#checkoutForm');
    if (form) form.onsubmit = checkoutSubmit;

  } else if (currentPage === 'pedidos') {
    app.innerHTML = renderOrders();

  } else if (currentPage === 'admin') {
    app.innerHTML = renderAdmin();
  }
}

// Sincronización automática con la base de datos MySQL (Single Source of Truth)
async function sincronizarConBackend(verbose) {
  if (typeof API !== 'undefined') {
    try {
      // Marcas y categorías salen de la base de datos (así los IDs coinciden con los productos)
      const [marcasBD, categoriasBD] = await Promise.all([
        API.get('/api/productos/marcas'),
        API.get('/api/productos/categorias')
      ]);
      if (marcasBD && marcasBD.length) {
        set('marcas', marcasBD.map(function (m) { return { id: m.id, nombre: m.nombre }; }));
      }
      if (categoriasBD && categoriasBD.length) {
        set('categorias', categoriasBD.map(function (c) { return { id: c.id, nombre: c.nombre, icon: c.icon }; }));
      }

      const productosBD = await API.listarProductos();
      if (productosBD && productosBD.length > 0) {
        const mapeados = productosBD.map(function (p) {
          return {
            id: p.id,
            nombre: p.nombre,
            categoria: p.categoriaId || (p.categoria ? p.categoria.id : 1),
            marca: p.marcaId || (p.marca ? p.marca.id : 1),
            modelo: p.modelo || '',
            sku: p.sku || '',
            precio: Number(p.precio),
            oferta: Number(p.oferta) || 0,
            stock: Number(p.stock),
            icon: p.icon || '📦',
            descripcion: p.descripcion || '',
            imagenUrl: p.imagenUrl || ''
          };
        });
        set('productos', mapeados);
        render();
        if (verbose) {
          console.log('✅ ElectroHogar: Base de datos sincronizada (' + productosBD.length + ' productos en vivo)');
        }
      }
    } catch (e) {
      console.warn('Aviso: Conectando con modo local.');
    }
  }
}

cargarDatosIniciales();

// Al volver de la página /registro (formulario del servidor) se abre el inicio de sesión
let parametros = new URLSearchParams(window.location.search);
if (parametros.has('registro') || parametros.has('login')) {
  currentPage = 'login';
  history.replaceState(null, '', '/');
}
render();
if (parametros.get('registro') === 'ok') {
  toast('Cuenta creada correctamente. Inicia sesión.');
}
sincronizarConBackend(true);
