package com.efe.tienda.controller;

import com.efe.tienda.dto.RegistroClienteDTO;
import com.efe.tienda.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Registro de clientes ("Crear cuenta") con un formulario HTML procesado en el servidor, sin JavaScript.
 *
 *   1. GET /registro muestra el formulario vacío (Thymeleaf).
 *   2. El navegador envía el formulario con un POST normal de HTML.
 *   3. Spring arma el objeto con @ModelAttribute y lo valida con @Valid.
 *   4. Si hay errores, se vuelve a mostrar la página con los mensajes junto a cada campo.
 *   5. Si todo está bien, se guardan el usuario y el cliente, y se redirige a la tienda para iniciar sesión.
 */
@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String formulario(Model model) {
        model.addAttribute("registroForm", new RegistroClienteDTO());
        return "servidor/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroClienteDTO form, BindingResult errores) {
        if (!errores.hasFieldErrors("correo") && usuarioService.existeCorreo(form.getCorreo())) {
            errores.rejectValue("correo", "duplicado", "Ese correo ya está registrado. Inicia sesión.");
        }
        if (!errores.hasFieldErrors("dni") && usuarioService.existeCuentaConDni(form.getDni())) {
            errores.rejectValue("dni", "duplicado", "Ya existe una cuenta con ese DNI.");
        }
        if (errores.hasErrors()) {
            return "servidor/registro";
        }
        usuarioService.registrarCliente(form);
        return "redirect:/?registro=ok";
    }
}
