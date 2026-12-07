package com.collecthub.collecthub.security;

import com.collecthub.collecthub.domain.Empresa;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TemaTienda {

    private static final String COLOR_POR_DEFECTO_PRIMARIO = "#198754";
    private static final String COLOR_POR_DEFECTO_SECUNDARIO = "#0dcaf0";
    private static final String HEX = "^#[0-9a-fA-F]{6}$";

    private final String nombre;
    private final String logoRuta;
    private final String colorPrimario;
    private final String colorSecundario;

    public static TemaTienda de(Empresa empresa) {
        return new TemaTienda(empresa.getNombre(), empresa.getLogoRuta(),
                empresa.getColorPrimario(), empresa.getColorSecundario());
    }

    public String css() {
        return ":root{--ch-primary:" + valido(colorPrimario, COLOR_POR_DEFECTO_PRIMARIO)
                + ";--ch-secondary:" + valido(colorSecundario, COLOR_POR_DEFECTO_SECUNDARIO) + ";}";
    }

    private static String valido(String color, String porDefecto) {
        return (color != null && color.matches(HEX)) ? color : porDefecto;
    }
}