/* Sesión (login y registro) conectados a la base de datos */

// Muestra el formulario de login o de registro
function formPage(tipo) {
  return plantilla(tipo === 'registro' ? 'tpl-registro' : 'tpl-login');
}

async function authSubmit(e, esRegistro) {
  e.preventDefault();
  let datos = Object.fromEntries(new FormData(e.target));
  let boton = e.target.querySelector('button');
  if (boton) boton.disabled = true;

  try {
    let respuesta;
    if (esRegistro) {
      // Crea el usuario (rol CLIENTE) y su ficha de cliente en la BD
      respuesta = await API.registrarCliente({
        nombres: datos.nombres.trim(),
        apellidos: datos.apellidos.trim(),
        dni: datos.dni.trim(),
        telefono: (datos.telefono || '').trim(),
        correo: datos.correo.trim().toLowerCase(),
        password: datos.password
      });
    } else {
      // Valida correo y contraseña contra la BD
      respuesta = await API.login(datos.correo.trim().toLowerCase(), datos.password);
    }
    set('sesionUsuario', respuesta.usuario);
    toast(esRegistro ? 'Cuenta creada correctamente' : 'Bienvenido, ' + respuesta.usuario.nombres);
    go('inicio');
  } catch (err) {
    if (boton) boton.disabled = false;
    let texto = String(err && err.message || '');
    toast(texto.includes('HTTP 401') ? 'Correo o contraseña incorrectos' : mensajeDeError(err));
  }
}

function logout() {
  set('sesionUsuario', null);
  toast('Sesión cerrada');
  go('inicio');
}
