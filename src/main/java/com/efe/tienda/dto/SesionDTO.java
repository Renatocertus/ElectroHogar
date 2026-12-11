package com.efe.tienda.dto;

import com.efe.tienda.model.Cliente;
import com.efe.tienda.model.Usuario;

/**
 * Datos del usuario que inició sesión. No incluye la contraseña.
 * rol = 2 para administrador y 1 para cliente (así lo usa el frontend).
 */
public class SesionDTO {
    private Long id;
    private String nombres;
    private String apellidos;
    private String correo;
    private String telefono;
    private String rolNombre;
    private int rol;
    private Long clienteId;
    private String dni;

    public SesionDTO(Usuario u, Cliente c) {
        this.id = u.getId();
        this.nombres = u.getNombres();
        this.apellidos = u.getApellidos();
        this.correo = u.getUsername();
        this.telefono = u.getTelefono();
        this.rolNombre = u.getRol() != null ? u.getRol().getNombre() : "ROLE_CLIENTE";
        this.rol = "ROLE_ADMIN".equals(this.rolNombre) ? 2 : 1;
        if (c != null) {
            this.clienteId = c.getId();
            this.dni = c.getNumeroDocumento();
        }
    }

    public Long getId() { return id; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }
    public String getRolNombre() { return rolNombre; }
    public int getRol() { return rol; }
    public Long getClienteId() { return clienteId; }
    public String getDni() { return dni; }
}
