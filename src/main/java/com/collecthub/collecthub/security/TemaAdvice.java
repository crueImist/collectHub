package com.collecthub.collecthub.security;

import com.collecthub.collecthub.domain.Empresa;
import com.collecthub.collecthub.repository.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

@ControllerAdvice
@RequiredArgsConstructor
public class TemaAdvice {

    private final EmpresaRepository empresaRepository;

    @ModelAttribute("tema")
    public TemaTienda tema(@AuthenticationPrincipal UsuarioSesion sesion,
            @PathVariable(value = "identificador", required = false) String identificador) {
        Empresa empresa = null;
        if (identificador != null) {
            empresa = empresaRepository.findByIdentificador(identificador).filter(Empresa::isActivo).orElse(null);
        } else if (sesion != null && sesion.getIdEmpresa() != null) {
            empresa = empresaRepository.findById(sesion.getIdEmpresa()).orElse(null);
        }
        return empresa == null ? null : TemaTienda.de(empresa);
    }
}