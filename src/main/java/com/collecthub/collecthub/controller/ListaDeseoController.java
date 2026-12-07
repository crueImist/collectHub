package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.ListaDeseo;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.ListaDeseoService;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Lista de deseos del cliente (HU-24). Solo el rol CLIENTE entra aquí (SecurityConfig).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/deseos")
public class ListaDeseoController {

    private final ListaDeseoService listaDeseoService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion, Model model) {
        List<ListaDeseo> deseos = listaDeseoService.getDeseos(sesion.getIdUsuario(), sesion.getIdEmpresa());
        model.addAttribute("deseos", deseos);
        model.addAttribute("totalDeseos", deseos.size());
        return "deseos/listado";
    }

    // Se agrega desde el detalle del producto y se regresa a ese mismo detalle
    @PostMapping("/agregar")
    public String agregar(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            listaDeseoService.agregar(sesion.getIdUsuario(), sesion.getIdEmpresa(), idProducto);
            mensaje(redirectAttributes, "todoOk", "deseos.agregado", locale);
        } catch (IllegalArgumentException e) {
            mensaje(redirectAttributes, "error", "carrito.error.producto", locale);
        }
        return "redirect:/tienda/" + sesion.getIdentificadorEmpresa() + "/catalogo/producto/" + idProducto;
    }

    // origen = "detalle" regresa al detalle del producto; si no, a la lista
    @PostMapping("/eliminar")
    public String eliminar(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idProducto,
            @RequestParam(defaultValue = "lista") String origen,
            RedirectAttributes redirectAttributes, Locale locale) {
        listaDeseoService.eliminar(sesion.getIdUsuario(), idProducto);
        mensaje(redirectAttributes, "todoOk", "deseos.eliminado", locale);
        if ("detalle".equals(origen)) {
            return "redirect:/tienda/" + sesion.getIdentificadorEmpresa() + "/catalogo/producto/" + idProducto;
        }
        return "redirect:/deseos/listado";
    }

    private void mensaje(RedirectAttributes redirectAttributes, String tipo, String clave, Locale locale) {
        redirectAttributes.addFlashAttribute(tipo, messageSource.getMessage(clave, null, locale));
    }
}
