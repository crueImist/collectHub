package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.Empresa;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.dto.RegistroClienteForm;
import com.collecthub.collecthub.dto.RestablecerClaveForm;
import com.collecthub.collecthub.service.EmpresaService;
import com.collecthub.collecthub.service.RegistroService;
import com.collecthub.collecthub.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;


@Controller
@RequiredArgsConstructor
@RequestMapping("/tienda/{identificador}/registro")
public class RegistroController {

    private final EmpresaService empresaService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;
    private final RegistroService registroService;

    @GetMapping("/tienda/{identificador}/registro")
    public String formulario(@PathVariable String identificador, Model model) {
        Optional<Empresa> empresa = empresaService.buscarActiva(identificador);
        if (empresa.isEmpty()) {
            return "redirect:/login";           
        }
        model.addAttribute("form", new RegistroClienteForm());
        return vista(model, empresa.get());
    }

    @PostMapping("/tienda/{identificador}/registro")
    public String registrar(@PathVariable String identificador,
            @Valid @ModelAttribute("form") RegistroClienteForm form, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Empresa> empresa = empresaService.buscarActiva(identificador);
        if (empresa.isEmpty()) {
            return "redirect:/login";
        }
        if (bindingResult.hasErrors()) {
            return vista(model, empresa.get());
        }
        try {
            usuarioService.registrarCliente(empresa.get(), form);
        } catch (IllegalStateException | DataIntegrityViolationException e) {
            // El correo ya existe en esta tienda (RN-03)
            bindingResult.rejectValue("correo", "correo.duplicado",
                    messageSource.getMessage("registro.error.correo", null, locale));
            return vista(model, empresa.get());
        }
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("registro.ok", null, locale));
        return "redirect:/tienda/" + empresa.get().getIdentificador() + "/login";
    }
    
    @GetMapping({"/registro/recordar", "/tienda/{identificador}/registro/recordar"})
    public String recordar(@PathVariable(required = false) String identificador, Model model) {
        if (tiendaInvalida(identificador)) {
            return "redirect:/login";
        }
        return vistaRecordar(model, identificador);
    }

    @PostMapping({"/registro/recordar", "/tienda/{identificador}/registro/recordar"})
    public String recordarUsuario(@PathVariable(required = false) String identificador,
            @RequestParam(required = false) String correo,
            Model model, RedirectAttributes redirectAttributes, Locale locale) {
        if (tiendaInvalida(identificador)) {
            return "redirect:/login";
        }
        if (correo == null || correo.isBlank() || correo.length() > 75) {
            model.addAttribute("error", messageSource.getMessage("recuperar.error.correo", null, locale));
            return vistaRecordar(model, identificador);
        }
        String urlBase = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        registroService.recordar(identificador, correo, urlBase, locale);

        // Siempre el mismo mensaje, exista o no el correo
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("recuperar.solicitud.ok", null, locale));
        return "redirect:" + rutaLogin(identificador);
    }

    // Enlace que llega por correo
    @GetMapping("/registro/restablecer/{token}")
    public String restablecer(@PathVariable String token, Model model) {
        model.addAttribute("form", new RestablecerClaveForm());
        return vistaRestablecer(model, token, registroService.buscarVigente(token).isPresent());
    }

    @PostMapping("/registro/restablecer/{token}")
    public String guardarClave(@PathVariable String token,
            @Valid @ModelAttribute("form") RestablecerClaveForm form, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes, Locale locale) {
        if (!bindingResult.hasErrors() && !form.getContrasena().equals(form.getConfirmar())) {
            bindingResult.rejectValue("confirmar", "recuperar.error.noCoincide",
                    messageSource.getMessage("recuperar.error.noCoincide", null, locale));
        }
        if (bindingResult.hasErrors()) {
            return vistaRestablecer(model, token, true);
        }
        try {
            Usuario usuario = registroService.restablecer(token, form.getContrasena());
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("recuperar.nueva.ok", null, locale));
            String identificador = (usuario.getEmpresa() == null) ? null : usuario.getEmpresa().getIdentificador();
            return "redirect:" + rutaLogin(identificador);
        } catch (IllegalArgumentException e) {
            // El enlace venció o ya se usó mientras el usuario escribía
            return vistaRestablecer(model, token, false);
        }
    }

    private boolean tiendaInvalida(String identificador) {
        return identificador != null && empresaService.buscarActiva(identificador).isEmpty();
    }

    private String rutaLogin(String identificador) {
        return (identificador == null || identificador.isBlank()) ? "/login" : "/tienda/" + identificador + "/login";
    }

    private String vistaRecordar(Model model, String identificador) {
        model.addAttribute("identificador", identificador);
        model.addAttribute("tiendaFija", identificador != null);
        return "registro/recordar";
    }

    private String vistaRestablecer(Model model, String token, boolean tokenValido) {
        model.addAttribute("token", token);
        model.addAttribute("tokenValido", tokenValido);
        return "registro/restablecer";
    }

    private String vista(Model model, Empresa empresa) {
        model.addAttribute("empresa", empresa);
        model.addAttribute("identificador", empresa.getIdentificador());
        return "registro/cliente";
    }
}
