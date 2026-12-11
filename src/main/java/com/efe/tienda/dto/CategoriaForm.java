package com.efe.tienda.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Datos que llegan desde el formulario HTML de categorías (Thymeleaf).
 * Las anotaciones de Bean Validation se revisan en el servidor con @Valid,
 * sin usar JavaScript en el navegador.
 */
public class CategoriaForm {

    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "[A-Za-z0-9]{2,10}", message = "El código debe tener de 2 a 10 letras o números, sin espacios")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite como máximo 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 255, message = "La descripción admite como máximo 255 caracteres")
    private String descripcion;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
