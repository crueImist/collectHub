package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.Pedido;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.dto.ResumenCliente;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.ClienteService;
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
 * Listado de clientes de la empresa y su historial de compras (HU-20).
 * Lo usan ADMIN_EMPRESA y VENTAS (SecurityConfig). Todo se filtra por la empresa de la sesión.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteService clienteService;
    private final PedidoClienteService pedidoClienteService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion, Model model) {
        List<ResumenCliente> clientes = clienteService.getResumenClientes(sesion.getIdEmpresa());
        model.addAttribute("clientes", clientes);
        model.addAttribute("totalClientes", clientes.size());
        return "cliente/listado";
    }

    @GetMapping("/{idUsuario}")
    public String historial(@AuthenticationPrincipal UsuarioSesion sesion,
            @PathVariable Integer idUsuario, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Usuario> cliente = clienteService.getCliente(sesion.getIdEmpresa(), idUsuario);
        if (cliente.isEmpty()) {
            return error(redirectAttributes, "cliente.error01", locale);
        }
        List<Pedido> pedidos = clienteService.getPedidos(sesion.getIdEmpresa(), idUsuario);
        model.addAttribute("cliente", cliente.get());
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("totalComprado", clienteService.totalComprado(pedidos));
        return "cliente/historial";
    }

    @GetMapping("/{idUsuario}/pedido/{idPedido}")
    public String detallePedido(@AuthenticationPrincipal UsuarioSesion sesion,
            @PathVariable Integer idUsuario, @PathVariable Integer idPedido, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Pedido> pedido = pedidoClienteService.getPedido(idPedido, idUsuario, sesion.getIdEmpresa());
        if (pedido.isEmpty()) {
            return error(redirectAttributes, "pedido.error01", locale);
        }
        model.addAttribute("pedido", pedido.get());
        model.addAttribute("detalles", pedidoClienteService.getDetalles(idPedido));
        model.addAttribute("urlRegresar", "/cliente/" + idUsuario);
        return "mispedidos/detalle";
    }

    private String error(RedirectAttributes redirectAttributes, String clave, Locale locale) {
        redirectAttributes.addFlashAttribute("error", messageSource.getMessage(clave, null, locale));
        return "redirect:/cliente/listado";
    }
}
