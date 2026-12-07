package com.collecthub.collecthub.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Montos de una compra antes de confirmarla (HU-11), con el impuesto y el envío que configuró la tienda (HU-22).
 */
@Getter
@AllArgsConstructor
public class ResumenCompra {

    private BigDecimal subtotal;
    private BigDecimal impuestoPorcentaje;
    private BigDecimal impuesto;
    private BigDecimal costoEnvio;
    private BigDecimal total;
}
