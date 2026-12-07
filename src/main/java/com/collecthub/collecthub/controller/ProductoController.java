package com.collecthub.collecthub.controller;

import com.collecthub.collecthub.domain.Empresa;
import com.collecthub.collecthub.domain.Producto;
import com.collecthub.collecthub.domain.ProductoImagen;
import com.collecthub.collecthub.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/tienda/{identificador}/producto")
public class ProductoController {

    private final ProductoService productoService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(@PathVariable String identificador, Model model,
            RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Empresa> empresa = productoService.getEmpresaActiva(identificador);
        if (empresa.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("tienda.error01", null, locale));
            return "redirect:/tienda";
        }
        List<Producto> productos = productoService.getProductos(empresa.get().getIdEmpresa());
        model.addAttribute("empresa", empresa.get());
        model.addAttribute("identificador", identificador);
        model.addAttribute("productos", productos);
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("categorias", productoService.getCategorias(empresa.get().getIdEmpresa()));
        return "producto/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@PathVariable String identificador, @Valid Producto producto,
            BindingResult bindingResult,
            @RequestParam(value = "imagenFiles", required = false) List<MultipartFile> imagenes,
            RedirectAttributes redirectAttributes, Locale locale) {

        Optional<Empresa> empresa = productoService.getEmpresaActiva(identificador);
        if (empresa.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("tienda.error01", null, locale));
            return "redirect:/tienda";
        }
        String destino = "redirect:/tienda/" + identificador + "/producto/listado";

        if (bindingResult.hasErrors()) {
            log.warn("Errores al registrar producto: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error04", null, locale)
                    + " " + camposConError(bindingResult));
            return destino;
        }
        try {
            int fallidas = productoService.registrar(producto, empresa.get(), imagenes);
            if (fallidas > 0) {
                redirectAttributes.addFlashAttribute("error",
                        messageSource.getMessage("producto.error06", new Object[]{fallidas}, locale));
            } else {
                redirectAttributes.addFlashAttribute("todoOk",
                        messageSource.getMessage("producto.guardado", null, locale));
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error07", null, locale));
        } catch (IllegalStateException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error08", null, locale));
        }
        return destino;
    }

    // ---- HU-16: editar, desactivar o eliminar un producto ----

    @GetMapping("/modificar/{idProducto}")
    public String modificar(@PathVariable String identificador, @PathVariable Integer idProducto,
            Model model, RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Empresa> empresa = productoService.getEmpresaActiva(identificador);
        if (empresa.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("tienda.error01", null, locale));
            return "redirect:/tienda";
        }
        Optional<Producto> producto = productoService.getProducto(idProducto, empresa.get().getIdEmpresa());
        if (producto.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error01", null, locale));
            return "redirect:/tienda/" + identificador + "/producto/listado";
        }
        List<ProductoImagen> imagenes = productoService.getImagenes(idProducto);
        model.addAttribute("empresa", empresa.get());
        model.addAttribute("identificador", identificador);
        model.addAttribute("producto", producto.get());
        model.addAttribute("imagenes", imagenes);
        model.addAttribute("espaciosImagen", ProductoService.MAX_IMAGENES - imagenes.size());
        model.addAttribute("categorias", productoService.getCategorias(empresa.get().getIdEmpresa()));
        return "producto/modifica";
    }

    @PostMapping("/modificar")
    public String modificar(@PathVariable String identificador, @Valid Producto producto,
            BindingResult bindingResult,
            @RequestParam(value = "imagenFiles", required = false) List<MultipartFile> imagenes,
            RedirectAttributes redirectAttributes, Locale locale) {

        Optional<Empresa> empresa = productoService.getEmpresaActiva(identificador);
        if (empresa.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("tienda.error01", null, locale));
            return "redirect:/tienda";
        }
        String destino = "redirect:/tienda/" + identificador + "/producto/listado";

        if (bindingResult.hasErrors() || producto.getIdProducto() == null) {
            log.warn("Errores al modificar producto: {}", bindingResult.getAllErrors());
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error04", null, locale)
                    + " " + camposConError(bindingResult));
            return (producto.getIdProducto() == null) ? destino
                    : "redirect:/tienda/" + identificador + "/producto/modificar/" + producto.getIdProducto();
        }
        try {
            int fallidas = productoService.modificar(producto, empresa.get(), imagenes);
            if (fallidas > 0) {
                redirectAttributes.addFlashAttribute("error",
                        messageSource.getMessage("producto.error06", new Object[]{fallidas}, locale));
            } else {
                redirectAttributes.addFlashAttribute("todoOk",
                        messageSource.getMessage("mensaje.actualizado", null, locale));
            }
        } catch (IllegalArgumentException e) {
            String clave = "producto".equals(e.getMessage()) ? "producto.error01" : "producto.error07";
            redirectAttributes.addFlashAttribute("error", messageSource.getMessage(clave, null, locale));
        } catch (IllegalStateException | DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error08", null, locale));
        }
        return destino;
    }

    @PostMapping("/eliminar")
    public String eliminar(@PathVariable String identificador, @RequestParam Integer idProducto,
            RedirectAttributes redirectAttributes, Locale locale) {
        Optional<Empresa> empresa = productoService.getEmpresaActiva(identificador);
        if (empresa.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("tienda.error01", null, locale));
            return "redirect:/tienda";
        }
        try {
            boolean eliminado = productoService.eliminar(idProducto, empresa.get().getIdEmpresa());
            // RN-11: si tiene pedidos o movimientos solo se inactiva, y se le avisa a la persona
            redirectAttributes.addFlashAttribute("todoOk", messageSource.getMessage(
                    eliminado ? "mensaje.eliminado" : "producto.inactivado", null, locale));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error01", null, locale));
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage("producto.error02", null, locale));
        }
        return "redirect:/tienda/" + identificador + "/producto/listado";
    }

    // Devuelve los campos que no pasaron la validacion, por ejemplo: [precio, categoria]
    private String camposConError(BindingResult bindingResult) {
        return bindingResult.getFieldErrors().stream()
                .map(e -> e.getField())
                .distinct()
                .toList()
                .toString();
    }
}
