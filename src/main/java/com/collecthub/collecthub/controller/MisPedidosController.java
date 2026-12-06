package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.PedidoClienteService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Estado e historial de pedidos del cliente que inició sesión (HU-19).
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/mis-pedidos")
public class MisPedidosController {

    private final PedidoClienteService pedidoClienteService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion, Model model) {
        List<Pedido> pedidos = pedidoClienteService.getPedidos(sesion.getIdUsuario(), sesion.getIdEmpresa());
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        return "mispedidos/listado";
    }

    @GetMapping("/{idPedido}")
    public String detalle(@AuthenticationPrincipal UsuarioSesion sesion,
            @PathVariable Integer idPedido, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Pedido> pedido = pedidoClienteService.getPedido(idPedido,
                sesion.getIdUsuario(), sesion.getIdEmpresa());
        if (pedido.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("pedido.error01", null, locale));
            return "redirect:/mis-pedidos/listado";
        }
        model.addAttribute("pedido", pedido.get());
        model.addAttribute("detalles", pedidoClienteService.getDetalles(idPedido));
        model.addAttribute("urlRegresar", "/mis-pedidos/listado");
        return "mispedidos/detalle";
    }
}
