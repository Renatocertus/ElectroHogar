package com.efe.tienda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos del "Formulario prueba" (veterinaria). Todos los campos son de texto. */
public class RegistroPruebaForm {

    @NotBlank(message = "Ingrese el nombre del cliente")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombreCliente;

    @Size(max = 20, message = "Máximo 20 caracteres")
    private String telefonoCliente;

    @NotBlank(message = "Ingrese el nombre de la mascota")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String nombreMascota;

    @NotBlank(message = "Ingrese la especie")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String especie;

    @NotBlank(message = "Ingrese la raza")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String raza;

    @Size(max = 30, message = "Máximo 30 caracteres")
    private String edad;

    @NotBlank(message = "Ingrese el motivo de la consulta")
    @Size(max = 200, message = "Máximo 200 caracteres")
    private String motivoConsulta;

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }
    public String getTelefonoCliente() { return telefonoCliente; }
    public void setTelefonoCliente(String telefonoCliente) { this.telefonoCliente = telefonoCliente; }
    public String getNombreMascota() { return nombreMascota; }
    public void setNombreMascota(String nombreMascota) { this.nombreMascota = nombreMascota; }
    public String getEspecie() { return especie; }
    public void setEspecie(String especie) { this.especie = especie; }
    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }
    public String getEdad() { return edad; }
    public void setEdad(String edad) { this.edad = edad; }
    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
}
