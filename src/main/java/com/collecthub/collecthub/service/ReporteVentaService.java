package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.EstadoPedido;
import com.collecthub.collecthub.repository.DetallePedidoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * @author gabri
 * 
 */
@Service
@RequiredArgsConstructor
public class ReporteVentaService {

    // solo ventas cobradas
    private static final List<EstadoPedido> ESTADOS_VENTA = List.of(
            EstadoPedido.PAGADO, EstadoPedido.EN_PREPARACION, EstadoPedido.ENVIADO, EstadoPedido.ENTREGADO);

    private final DetallePedidoRepository detallePedidoRepository;

    @Transactional(readOnly = true)
    public List<Object[]> ventasPorProducto(Integer idEmpresa, LocalDate desde, LocalDate hasta,
            Integer idCategoria, Integer idProducto) {
        return detallePedidoRepository.ventasPorProducto(idEmpresa, ESTADOS_VENTA,
                inicio(desde), fin(hasta), id(idCategoria), id(idProducto));
    }

    @Transactional(readOnly = true)
    public List<Object[]> ventasPorCategoria(Integer idEmpresa, LocalDate desde, LocalDate hasta,
            Integer idCategoria, Integer idProducto) {
        return detallePedidoRepository.ventasPorCategoria(idEmpresa, ESTADOS_VENTA,
                inicio(desde), fin(hasta), id(idCategoria), id(idProducto));
    }

    @Transactional(readOnly = true)
    public long contarPedidos(Integer idEmpresa, LocalDate desde, LocalDate hasta,
            Integer idCategoria, Integer idProducto) {
        Long total = detallePedidoRepository.contarPedidos(idEmpresa, ESTADOS_VENTA,
                inicio(desde), fin(hasta), id(idCategoria), id(idProducto));
        return (total == null) ? 0 : total;
    }
    
    public long totalUnidades(List<Object[]> filas) {
        long total = 0;
        for (Object[] fila : filas) {
            total += ((Number) fila[4]).longValue();
        }
        return total;
    }

    public BigDecimal totalMonto(List<Object[]> filas) {
        BigDecimal total = BigDecimal.ZERO;
        for (Object[] fila : filas) {
            total = total.add((BigDecimal) fila[5]);
        }
        return total;
    }

    private LocalDateTime inicio(LocalDate desde) {
        return (desde == null) ? LocalDate.of(2000, 1, 1).atStartOfDay() : desde.atStartOfDay();
    }

    // día "hasta" se incluye completo
    private LocalDateTime fin(LocalDate hasta) {
        return (hasta == null) ? LocalDate.of(2999, 12, 31).atStartOfDay() : hasta.plusDays(1).atStartOfDay();
    }

    private Integer id(Integer valor) {
        return (valor == null) ? 0 : valor;
    }
}
