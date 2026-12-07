package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.CategoriaService;
import com.collecthub.collecthub.service.ProductoService;
import com.collecthub.collecthub.service.ReporteVentaService;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 
 * @author gabri
 * 
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/reporte")
public class ReporteController {

    private final ReporteVentaService reporteVentaService;
    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final MessageSource messageSource;

    @GetMapping("/ventas")
    public String ventas(@AuthenticationPrincipal UsuarioSesion sesion, Model model, Locale locale) {
        return generarReporte(sesion, null, null, null, null, model, locale);
    }

    @PostMapping("/ventas")
    public String consultaVentas(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) Integer idProducto,
            Model model, Locale locale) {
        return generarReporte(sesion, desde, hasta, idCategoria, idProducto, model, locale);
    }

    private String generarReporte(UsuarioSesion sesion, LocalDate desde, LocalDate hasta,
            Integer idCategoria, Integer idProducto, Model model, Locale locale) {
        Integer idEmpresa = sesion.getIdEmpresa();

        List<Object[]> porProducto = List.of();
        List<Object[]> porCategoria = List.of();
        long pedidos = 0;

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            model.addAttribute("error", messageSource.getMessage("reporte.error.fechas", null, locale));
        } else {
            porProducto = reporteVentaService.ventasPorProducto(idEmpresa, desde, hasta, idCategoria, idProducto);
            porCategoria = reporteVentaService.ventasPorCategoria(idEmpresa, desde, hasta, idCategoria, idProducto);
            pedidos = reporteVentaService.contarPedidos(idEmpresa, desde, hasta, idCategoria, idProducto);
        }

        model.addAttribute("porProducto", porProducto);
        model.addAttribute("porCategoria", porCategoria);
        model.addAttribute("totalPedidos", pedidos);
        model.addAttribute("totalUnidades", reporteVentaService.totalUnidades(porProducto));
        model.addAttribute("totalMonto", reporteVentaService.totalMonto(porProducto));

        // filtros
        model.addAttribute("categorias", categoriaService.getCategorias(idEmpresa));
        model.addAttribute("productos", productoService.getProductos(idEmpresa));
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("idCategoria", idCategoria);
        model.addAttribute("idProducto", idProducto);
        return "reporte/ventas";
    }
}
