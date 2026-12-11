package com.efe.tienda.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que llegan desde el formulario HTML de registro de clientes (Thymeleaf).
 */
public class ClienteForm {

    @NotBlank(message = "Seleccione el tipo de documento")
    @Pattern(regexp = "DNI|RUC|CE", message = "Tipo de documento no válido")
    private String tipoDocumento = "DNI";

    @NotBlank(message = "El número de documento es obligatorio")
    @Pattern(regexp = "\\d{8,12}", message = "El documento debe tener entre 8 y 12 dígitos")
    private String numeroDocumento;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombres;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String apellidos;

    @NotBlank(message = "Seleccione el sexo")
    @Pattern(regexp = "M|F|O", message = "Sexo no válido")
    private String sexo;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingrese un correo válido")
    private String correo;

    @Pattern(regexp = "^$|\\d{9}", message = "El celular debe tener 9 dígitos")
    private String telefono;

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
}
