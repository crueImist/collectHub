package com.collectHub.controller;

import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.ListaDeseoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/fav")
public class ListaDeseoController {

    private final ListaDeseoService listaDeseoService;

    @GetMapping
    public String listado(
            @AuthenticationPrincipal UsuarioSesion sesion,
            Model model) {

        model.addAttribute(
                "productos",
                listaDeseoService.listar(sesion.getIdUsuario()));

        return "fav/listado";
    }

    @PostMapping("/agregar/{idProducto}")
    public String agregar(
            @PathVariable Integer idProducto,
            @AuthenticationPrincipal UsuarioSesion sesion,
            RedirectAttributes redirectAttributes) {

        try {
            listaDeseoService.agregar(
                    sesion.getIdUsuario(), idProducto);

            redirectAttributes.addFlashAttribute(
                    "todoOk", "Producto agregado a la lista de deseos.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error", "No se pudo agregar el producto a la lista.");
        }

        return "redirect:/fav";
    }

    @PostMapping("/eliminar/{idProducto}")
    public String eliminar(
            @PathVariable Integer idProducto,
            @AuthenticationPrincipal UsuarioSesion sesion,
            RedirectAttributes redirectAttributes) {

        listaDeseoService.eliminar(
                sesion.getIdUsuario(), idProducto);

        redirectAttributes.addFlashAttribute(
                "todoOk", "Producto eliminado de la lista de deseos.");

        return "redirect:/fav";
    }
}
