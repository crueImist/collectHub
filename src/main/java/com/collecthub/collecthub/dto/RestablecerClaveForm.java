package com.collecthub.collecthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** HU-15: formulario para crear la contraseña nueva. 
 * 
 * @author gabri
 * 
 */
@Getter
@Setter
public class RestablecerClaveForm {

    @NotBlank
    @Size(min = RegistroEmpresaForm.CLAVE_MINIMA, max = 72)
    private String contrasena;

    @NotBlank
    @Size(max = 72)
    private String confirmar;
}
