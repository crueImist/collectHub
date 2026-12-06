package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.Bitacora;
import com.collecthub.collecthub.security.UsuarioSesion;
import com.collecthub.collecthub.service.BitacoraService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 
 * @author gabri
 * 
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/bitacora")
public class BitacoraController {

    private final BitacoraService bitacoraService;

    @GetMapping("/listado")
    public String listado(@AuthenticationPrincipal UsuarioSesion sesion,
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model) {
        model.addAttribute("registros", bitacoraService.buscar(sesion.getIdEmpresa(), accion, desde, hasta));
        model.addAttribute("acciones", Bitacora.ACCIONES);
        model.addAttribute("accion", accion);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("maximo", bitacoraService.getMaximoRegistros());
        return "bitacora/listado";
    }
}
