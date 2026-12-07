package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.EstadoPedido;
import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.PedidoService;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pedidos de la empresa para el personal de ventas (HU-12): consultarlos y cambiar su estado.
 * Lo usan ADMIN_EMPRESA y VENTAS (SecurityConfig).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/pedido")
public class PedidoController {

    private final PedidoService pedidoService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam(required = false) EstadoPedido estado, Model model) {
        List<Pedido> pedidos = pedidoService.getPedidosEmpresa(sesion.getIdEmpresa(), estado);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("estados", EstadoPedido.values());
        model.addAttribute("estadoFiltro", estado);
        return "pedido/listado";
    }

    @GetMapping("/{idPedido}")
    public String detalle(@AuthenticationPrincipal UsuarioSesion sesion, @PathVariable Integer idPedido,
            Model model, RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Pedido> pedido = pedidoService.getPedidoEmpresa(idPedido, sesion.getIdEmpresa());
        if (pedido.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("pedido.error01", null, locale));
            return "redirect:/pedido/listado";
        }
        model.addAttribute("pedido", pedido.get());
        model.addAttribute("detalles", pedidoService.getDetalles(idPedido));
        model.addAttribute("urlRegresar", "/pedido/listado");
        return "pedido/detalle";
    }

    @PostMapping("/estado")
    public String cambiarEstado(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam Integer idPedido, @RequestParam EstadoPedido estado,
            RedirectAttributes redirectAttributes, Locale locale) {
        try {
            pedidoService.cambiarEstado(idPedido, sesion.getIdEmpresa(), sesion.getIdUsuario(), estado);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("pedido.estado.cambiado", null, locale));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("pedido.error01", null, locale));
            return "redirect:/pedido/listado";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("pedido.error.estado", null, locale));
        }
        return "redirect:/pedido/" + idPedido;
    }
}
