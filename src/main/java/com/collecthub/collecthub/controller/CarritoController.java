package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.CarritoDetalle;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.CarritoService;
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
 * Carrito del cliente (HU-18). Solo el rol CLIENTE entra aquí (SecurityConfig).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion, Model model) {
        List<CarritoDetalle> detalles = carritoService.getDetalles(sesion.getIdUsuario(), sesion.getIdEmpresa());
        model.addAttribute("detalles", detalles);
        model.addAttribute("totalCarrito", carritoService.calcularTotal(detalles));
        model.addAttribute("unidades", carritoService.contarUnidades(detalles));
        return "carrito/listado";
    }

    @PostMapping("/agregar")
    public String agregar(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idProducto,
            @RequestParam(defaultValue = "1") Integer cantidad,
            RedirectAttributes redirectAttributes, Locale locale) {
        String destino = "redirect:/tienda/" + sesion.getIdentificadorEmpresa() + "/catalogo";
        try {
            carritoService.agregar(sesion.getIdUsuario(), sesion.getIdEmpresa(), idProducto, cantidad);
            mensaje(redirectAttributes, "todoOk", "carrito.agregado", locale);
        } catch (IllegalArgumentException e) {
            mensaje(redirectAttributes, "error", "carrito.error.producto", locale);
        } catch (IllegalStateException e) {
            mensaje(redirectAttributes, "error", "carrito.error.stock", locale);
        }
        return destino;
    }

    @PostMapping("/actualizar")
    public String actualizar(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idCarritoDetalle,
            @RequestParam Integer cantidad,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            carritoService.actualizarCantidad(sesion.getIdUsuario(), sesion.getIdEmpresa(),
                    idCarritoDetalle, cantidad);
            mensaje(redirectAttributes, "todoOk", "carrito.actualizado", locale);
        } catch (IllegalArgumentException e) {
            String clave = "cantidad".equals(e.getMessage()) ? "carrito.error.cantidad" : "carrito.error.actualizar";
            mensaje(redirectAttributes, "error", clave, locale);
        } catch (IllegalStateException e) {
            mensaje(redirectAttributes, "error", "carrito.error.stock", locale);
        }
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar")
    public String eliminar(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idCarritoDetalle,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            carritoService.eliminar(sesion.getIdUsuario(), sesion.getIdEmpresa(), idCarritoDetalle);
            mensaje(redirectAttributes, "todoOk", "carrito.eliminado", locale);
        } catch (IllegalArgumentException e) {
            mensaje(redirectAttributes, "error", "carrito.error.actualizar", locale);
        }
        return "redirect:/carrito";
    }

    private void mensaje(RedirectAttributes redirectAttributes, String tipo, String clave, Locale locale) {
        redirectAttributes.addFlashAttribute(tipo, messageSource.getMessage(clave, null, locale));
    }
}
