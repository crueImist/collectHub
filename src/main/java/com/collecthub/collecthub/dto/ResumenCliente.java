package com.collecthub.collecthub.dto;

import com.collecthub.collecthub.domain.Usuario;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Fila del listado de clientes para ventas (HU-20): el cliente y un resumen de sus compras.
 * Los pedidos cancelados cuentan en cantidadPedidos pero no en totalComprado.
 */
@Getter
@AllArgsConstructor
public class ResumenCliente {

    private Usuario cliente;
    private long cantidadPedidos;
    private BigDecimal totalComprado;
    private LocalDateTime ultimaCompra;
}
