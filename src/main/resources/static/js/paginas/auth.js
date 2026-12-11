/* Inicio de sesión contra la base de datos (el registro es la página /registro, sin JavaScript) */

function formPage() {
  return plantilla('tpl-login');
}

async function authSubmit(e) {
  e.preventDefault();
  let datos = Object.fromEntries(new FormData(e.target));
  let boton = e.target.querySelector('button');
  if (boton) boton.disabled = true;

  try {
    // Valida correo y contraseña contra la BD
    let respuesta = await API.login(datos.correo.trim().toLowerCase(), datos.password);
    set('sesionUsuario', respuesta.usuario);
    toast('Bienvenido, ' + respuesta.usuario.nombres);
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
