package com.efe.tienda.controller;

import com.efe.tienda.dto.RegistroPruebaForm;
import com.efe.tienda.service.RegistroPruebaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * "Formulario prueba": formulario de atención veterinaria sin JavaScript que guarda en la tabla tabla_prueba.
 * Mismo flujo que el registro: GET muestra la página, POST valida (@Valid) y guarda, y se redirige
 * al GET (patrón Post/Redirect/Get) para mostrar la tabla actualizada.
 */
@Controller
public class FormularioPruebaController {

    private final RegistroPruebaService registroPruebaService;

    public FormularioPruebaController(RegistroPruebaService registroPruebaService) {
        this.registroPruebaService = registroPruebaService;
    }

    @GetMapping("/formulario-prueba")
    public String formulario(Model model) {
        if (!model.containsAttribute("pruebaForm")) {
            model.addAttribute("pruebaForm", new RegistroPruebaForm());
        }
        model.addAttribute("registros", registroPruebaService.listar());
        return "servidor/formulario-prueba";
    }

    @PostMapping("/formulario-prueba")
    public String registrar(@Valid @ModelAttribute("pruebaForm") RegistroPruebaForm form,
                            BindingResult errores, Model model, RedirectAttributes redirect) {
        if (errores.hasErrors()) {
            model.addAttribute("registros", registroPruebaService.listar());
            return "servidor/formulario-prueba";
        }
        registroPruebaService.registrar(form);
        redirect.addFlashAttribute("mensaje", "Registro de " + form.getNombreMascota().trim() + " guardado en tabla_prueba.");
        return "redirect:/formulario-prueba";
    }
}
