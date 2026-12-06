package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.Bitacora;
import com.collecthub.collecthub.domain.Usuario;
import com.collecthub.collecthub.repository.BitacoraRepository;
import com.collecthub.collecthub.repository.EmpresaRepository;
import com.collecthub.collecthub.repository.UsuarioRepository;
import com.collecthub.collecthub.security.UsuarioSesion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * @author gabri
 * 
 */
@Service
@RequiredArgsConstructor
public class BitacoraService {

    private static final int MAXIMO_REGISTROS = 200;
    private static final int MAXIMO_DETALLE = 500;

    private final BitacoraRepository bitacoraRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public void registrar(Integer idEmpresa, String accion, String detalle) {
        Bitacora registro = new Bitacora();
        registro.setEmpresa(idEmpresa == null ? null : empresaRepository.getReferenceById(idEmpresa));
        registro.setUsuario(usuarioActual());
        registro.setAccion(accion);
        registro.setDetalle(recortar(detalle));
        bitacoraRepository.save(registro);
    }

    // atajos

    @Transactional
    public void registrarCambioPrecio(Integer idEmpresa, String producto, BigDecimal anterior, BigDecimal nuevo) {
        if (anterior != null && nuevo != null && anterior.compareTo(nuevo) == 0) {
            return;
        }
        registrar(idEmpresa, Bitacora.PRECIO_CAMBIADO,
                "Producto " + producto + ": precio " + anterior + " -> " + nuevo);
    }

    @Transactional
    public void registrarEstadoPedido(Integer idEmpresa, Integer idPedido, String anterior, String nuevo) {
        registrar(idEmpresa, Bitacora.PEDIDO_ESTADO,
                "Pedido #" + idPedido + ": estado " + anterior + " -> " + nuevo);
    }

    @Transactional(readOnly = true)
    public List<Bitacora> buscar(Integer idEmpresa, String accion, LocalDate desde, LocalDate hasta) {
        String tipo = (accion != null && Bitacora.ACCIONES.contains(accion)) ? accion : "";
        LocalDateTime inicio = (desde == null) ? LocalDate.of(2000, 1, 1).atStartOfDay() : desde.atStartOfDay();
        LocalDateTime fin = (hasta == null) ? LocalDate.of(2999, 12, 31).atStartOfDay() : hasta.plusDays(1).atStartOfDay();
        return bitacoraRepository.buscar(idEmpresa, tipo, inicio, fin, PageRequest.of(0, MAXIMO_REGISTROS));
    }

    public int getMaximoRegistros() {
        return MAXIMO_REGISTROS;
    }

    private Usuario usuarioActual() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioSesion sesion) {
            return usuarioRepository.getReferenceById(sesion.getIdUsuario());
        }
        return null;
    }

    private String recortar(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= MAXIMO_DETALLE ? texto : texto.substring(0, MAXIMO_DETALLE);
    }
}
