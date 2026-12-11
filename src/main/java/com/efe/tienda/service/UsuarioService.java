package com.efe.tienda.service;

import com.efe.tienda.dto.RegistroClienteDTO;
import com.efe.tienda.dto.SesionDTO;
import com.efe.tienda.model.Cliente;
import com.efe.tienda.model.Rol;
import com.efe.tienda.model.Usuario;
import com.efe.tienda.repository.ClienteRepository;
import com.efe.tienda.repository.RolRepository;
import com.efe.tienda.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final ClienteRepository clienteRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          ClienteRepository clienteRepository) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.clienteRepository = clienteRepository;
    }

    public Optional<SesionDTO> iniciarSesion(String correo, String password) {
        if (correo == null || password == null) return Optional.empty();
        return login(correo.trim().toLowerCase(), password)
                .map(u -> new SesionDTO(u, clienteRepository.findByUsuarioId(u.getId()).orElse(null)));
    }

    public boolean existeCorreo(String correo) {
        return correo != null && usuarioRepository.existsByUsername(correo.trim().toLowerCase());
    }

    public boolean existeCuentaConDni(String dni) {
        return dni != null && clienteRepository.findByNumeroDocumento(dni.trim())
                .map(c -> c.getUsuario() != null).orElse(false);
    }

    /**
     * Registro desde "Crear cuenta": crea el Usuario (rol CLIENTE) y su Cliente con el DNI.
     * Si el DNI ya existía como cliente sin cuenta (por ejemplo, registrado en Gestión), se vincula.
     */
    @Transactional
    public SesionDTO registrarCliente(RegistroClienteDTO dto) {
        String correo = dto.getCorreo().trim().toLowerCase();
        if (usuarioRepository.existsByUsername(correo)) {
            throw new IllegalArgumentException("Ese correo ya está registrado. Inicia sesión.");
        }
        Cliente cliente = clienteRepository.findByNumeroDocumento(dto.getDni()).orElse(null);
        if (cliente != null && cliente.getUsuario() != null) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese DNI.");
        }

        Rol rolCliente = rolRepository.findByNombre("ROLE_CLIENTE")
                .orElseGet(() -> rolRepository.save(new Rol(null, "ROLE_CLIENTE", "Cliente de la tienda")));
        Usuario usuario = new Usuario();
        usuario.setUsername(correo);
        usuario.setPassword(dto.getPassword());
        usuario.setNombres(dto.getNombres().trim());
        usuario.setApellidos(dto.getApellidos().trim());
        usuario.setTelefono(dto.getTelefono());
        usuario.setEstado("ACTIVO");
        usuario.setEsPersonal(false);
        usuario.setRol(rolCliente);
        usuario = usuarioRepository.save(usuario);

        if (cliente == null) {
            cliente = new Cliente();
            cliente.setTipoDocumento("DNI");
            cliente.setNumeroDocumento(dto.getDni());
        }
        cliente.setNombres(usuario.getNombres());
        cliente.setApellidos(usuario.getApellidos());
        cliente.setCorreo(correo);
        cliente.setTelefono(dto.getTelefono());
        cliente.setSexo(dto.getSexo());
        cliente.setUsuario(usuario);
        cliente = clienteRepository.save(cliente);

        return new SesionDTO(usuario, cliente);
    }

    public Optional<Usuario> login(String username, String password) {
        return usuarioRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password) && "ACTIVO".equalsIgnoreCase(u.getEstado()));
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public List<Usuario> listarPersonal() {
        return usuarioRepository.findByEsPersonalTrue();
    }

    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Transactional
    public Usuario registrarUsuario(Usuario usuario, String nombreRol) {
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException("El usuario o correo ya está registrado: " + usuario.getUsername());
        }

        Rol rol = rolRepository.findByNombre(nombreRol != null ? nombreRol : "ROLE_CLIENTE")
                .orElseGet(() -> rolRepository.save(new Rol(null, nombreRol, "Rol creado automáticamente")));

        usuario.setRol(rol);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizarEstado(Long id, String nuevoEstado) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
        usuario.setEstado(nuevoEstado);
        return usuarioRepository.save(usuario);
    }

    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }
}
