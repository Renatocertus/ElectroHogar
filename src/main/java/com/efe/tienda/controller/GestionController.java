package com.efe.tienda.controller;

import com.efe.tienda.dto.CategoriaForm;
import com.efe.tienda.dto.ClienteForm;
import com.efe.tienda.service.CategoriaService;
import com.efe.tienda.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador MVC (no REST) de las páginas de gestión.
 *
 * Flujo sin JavaScript:
 *   1. GET  muestra la página: Thymeleaf pinta la tabla y el formulario vacío.
 *   2. El navegador envía el formulario con un POST normal de HTML.
 *   3. Spring arma el objeto con @ModelAttribute y lo valida con @Valid.
 *   4. Si hay errores, se vuelve a mostrar la página con los mensajes.
 *   5. Si todo está bien, el servicio guarda en la base de datos y se redirige
 *      al GET (patrón Post/Redirect/Get), que ya muestra el nuevo registro.
 */
@Controller
@RequestMapping("/gestion")
public class GestionController {

    private final CategoriaService categoriaService;
    private final ClienteService clienteService;

    public GestionController(CategoriaService categoriaService, ClienteService clienteService) {
        this.categoriaService = categoriaService;
        this.clienteService = clienteService;
    }

    // ===================== CATEGORÍAS =====================

    @GetMapping("/categorias")
    public String categorias(Model model) {
        if (!model.containsAttribute("categoriaForm")) {
            model.addAttribute("categoriaForm", new CategoriaForm());
        }
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "gestion/categorias";
    }

    @PostMapping("/categorias")
    public String registrarCategoria(@Valid @ModelAttribute("categoriaForm") CategoriaForm form,
                                     BindingResult errores,
                                     Model model,
                                     RedirectAttributes redirect) {
        if (!errores.hasFieldErrors("codigo") && categoriaService.existeCodigo(form.getCodigo())) {
            errores.rejectValue("codigo", "duplicado", "Ya existe una categoría con ese código");
        }
        if (!errores.hasFieldErrors("nombre") && categoriaService.existeNombre(form.getNombre())) {
            errores.rejectValue("nombre", "duplicado", "Ya existe una categoría con ese nombre");
        }
        if (errores.hasErrors()) {
            model.addAttribute("categorias", categoriaService.listarTodas());
            return "gestion/categorias";
        }
        categoriaService.registrar(form);
        redirect.addFlashAttribute("mensaje", "Categoría \"" + form.getNombre().trim() + "\" registrada en la base de datos.");
        return "redirect:/gestion/categorias";
    }

    // ===================== CLIENTES =====================

    @GetMapping("/clientes")
    public String clientes(Model model) {
        if (!model.containsAttribute("clienteForm")) {
            model.addAttribute("clienteForm", new ClienteForm());
        }
        model.addAttribute("clientes", clienteService.listarRecientes());
        return "gestion/clientes";
    }

    @PostMapping("/clientes")
    public String registrarCliente(@Valid @ModelAttribute("clienteForm") ClienteForm form,
                                   BindingResult errores,
                                   Model model,
                                   RedirectAttributes redirect) {
        if (!errores.hasFieldErrors("numeroDocumento") && clienteService.existeDocumento(form.getNumeroDocumento())) {
            errores.rejectValue("numeroDocumento", "duplicado", "Ya existe un cliente con ese documento");
        }
        if (errores.hasErrors()) {
            model.addAttribute("clientes", clienteService.listarRecientes());
            return "gestion/clientes";
        }
        clienteService.registrar(form);
        redirect.addFlashAttribute("mensaje", "Cliente " + form.getNombres().trim() + " " + form.getApellidos().trim()
                + " registrado en la base de datos.");
        return "redirect:/gestion/clientes";
    }
}
