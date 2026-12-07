package com.collecthub.collecthub.service;

import com.collecthub.collecthub.domain.Categoria;
import com.collecthub.collecthub.domain.Empresa;
import com.collecthub.collecthub.domain.Producto;
import com.collecthub.collecthub.domain.ProductoImagen;
import com.collecthub.collecthub.repository.CarritoDetalleRepository;
import com.collecthub.collecthub.repository.CategoriaRepository;
import com.collecthub.collecthub.repository.DetallePedidoRepository;
import com.collecthub.collecthub.repository.EmpresaRepository;
import com.collecthub.collecthub.repository.MovimientoInventarioRepository;
import com.collecthub.collecthub.repository.ProductoImagenRepository;
import com.collecthub.collecthub.repository.ProductoRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoService {

    public static final int MAX_IMAGENES = 5;

    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository productoImagenRepository;
    private final CategoriaRepository categoriaRepository;
    private final EmpresaRepository empresaRepository;
    private final FirebaseStorageService firebaseStorageService;
    private final DetallePedidoRepository detallePedidoRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final CarritoDetalleRepository carritoDetalleRepository;
    private final BitacoraService bitacoraService;

    

    @Transactional(readOnly = true)
    public List<Empresa> getEmpresasActivas() {
        return empresaRepository.listarActivas();
    }

    
    @Transactional(readOnly = true)
    public Optional<Empresa> getEmpresaActiva(String identificador) {
        return empresaRepository.buscarPorIdentificador(identificador)
                .filter(Empresa::isActivo);
    }

    

    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(Integer idEmpresa) {
        return categoriaRepository.listarActivasPorEmpresa(idEmpresa);
    }

    
    @Transactional(readOnly = true)
    public List<Producto> getProductos(Integer idEmpresa) {
        return productoRepository.listarPorEmpresa(idEmpresa);
    }

    
    @Transactional(readOnly = true)
    public List<Producto> buscar(Integer idEmpresa, String nombre, Integer idCategoria,
            BigDecimal precioMin, BigDecimal precioMax, boolean soloDisponibles) {
        String texto = (nombre == null) ? "" : nombre.trim();
        Integer categoria = (idCategoria == null) ? 0 : idCategoria;
        BigDecimal minimo = (precioMin == null) ? BigDecimal.ZERO : precioMin;
        BigDecimal maximo = (precioMax == null) ? new BigDecimal("9999999999.99") : precioMax;
        return productoRepository.buscar(idEmpresa, texto, categoria, minimo, maximo, soloDisponibles);
    }

    
    @Transactional
    public int registrar(Producto producto, Empresa empresa, List<MultipartFile> imagenes) {
        Integer idCategoria = (producto.getCategoria() == null)
                ? null : producto.getCategoria().getIdCategoria();
        
        Categoria categoria = categoriaRepository.findById(idCategoria == null ? -1 : idCategoria)
                .filter(c -> c.isActivo()
                && c.getEmpresa().getIdEmpresa().equals(empresa.getIdEmpresa()))
                .orElseThrow(() -> new IllegalArgumentException("categoria"));

        producto.setCodigo(producto.getCodigo().trim());
        if (productoRepository.contarPorCodigo(empresa.getIdEmpresa(), producto.getCodigo()) > 0) {
            throw new IllegalStateException("codigo");
        }

        
        producto.setIdProducto(null);
        producto.setRutaImagen(null);
        producto.setEmpresa(empresa);
        producto.setCategoria(categoria);
        producto.setActivo(true);
        producto = productoRepository.save(producto);

        return guardarImagenes(producto, empresa, imagenes);
    }

    // ---- HU-16 (editar, desactivar o eliminar) y HU-17 (detalle) ----

    // Producto de la empresa, activo o no (para modificarlo)
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto, Integer idEmpresa) {
        return productoRepository.buscarPorIdYEmpresa(idProducto, idEmpresa);
    }

    // Solo productos activos (catálogo y detalle públicos)
    @Transactional(readOnly = true)
    public Optional<Producto> getProductoActivo(Integer idProducto, Integer idEmpresa) {
        return productoRepository.buscarPorIdYEmpresa(idProducto, idEmpresa).filter(Producto::isActivo);
    }

    @Transactional(readOnly = true)
    public List<ProductoImagen> getImagenes(Integer idProducto) {
        return productoImagenRepository.listarPorProducto(idProducto);
    }

    /**
     * Modifica los datos del producto (HU-16). Las existencias NO se cambian aquí:
     * se ajustan en Inventario (HU-13) para que quede el motivo en el historial.
     * Errores: IllegalArgumentException("producto" | "categoria"), IllegalStateException("codigo").
     */
    @Transactional
    public int modificar(Producto producto, Empresa empresa, List<MultipartFile> imagenes) {
        Producto actual = productoRepository.buscarPorIdYEmpresa(producto.getIdProducto(), empresa.getIdEmpresa())
                .orElseThrow(() -> new IllegalArgumentException("producto"));

        Integer idCategoria = (producto.getCategoria() == null)
                ? null : producto.getCategoria().getIdCategoria();
        Categoria categoria = categoriaRepository.findById(idCategoria == null ? -1 : idCategoria)
                .filter(c -> c.isActivo()
                && c.getEmpresa().getIdEmpresa().equals(empresa.getIdEmpresa()))
                .orElseThrow(() -> new IllegalArgumentException("categoria"));

        String codigo = producto.getCodigo().trim();
        if (!actual.getCodigo().equals(codigo)
                && productoRepository.contarPorCodigo(empresa.getIdEmpresa(), codigo) > 0) {
            throw new IllegalStateException("codigo");
        }

        // HU-25: los cambios de precio quedan en la bitácora
        bitacoraService.registrarCambioPrecio(empresa.getIdEmpresa(),
                actual.getNombre() + " (" + actual.getCodigo() + ")", actual.getPrecio(), producto.getPrecio());

        actual.setCodigo(codigo);
        actual.setNombre(producto.getNombre());
        actual.setSerieFranquicia(producto.getSerieFranquicia());
        actual.setFabricante(producto.getFabricante());
        actual.setEscala(producto.getEscala());
        actual.setDescripcion(producto.getDescripcion());
        actual.setPrecio(producto.getPrecio());
        actual.setStockMinimo(producto.getStockMinimo());
        actual.setCategoria(categoria);
        actual.setActivo(producto.isActivo());
        productoRepository.save(actual);

        return guardarImagenes(actual, empresa, imagenes);
    }

    /**
     * Elimina el producto (HU-16). RN-11: si tiene pedidos o movimientos de inventario no se borra,
     * se inactiva. Devuelve true si se eliminó y false si solo se inactivó.
     */
    @Transactional
    public boolean eliminar(Integer idProducto, Integer idEmpresa) {
        Producto producto = productoRepository.buscarPorIdYEmpresa(idProducto, idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("producto"));

        if (detallePedidoRepository.existsByProductoIdProducto(idProducto)
                || movimientoRepository.existsByProductoIdProducto(idProducto)) {
            producto.setActivo(false);
            productoRepository.save(producto);
            return false;
        }
        carritoDetalleRepository.eliminarPorProducto(idProducto);
        productoRepository.delete(producto);   // las imágenes y la lista de deseos se borran en cascada (BD)
        return true;
    }

    private int guardarImagenes(Producto producto, Empresa empresa, List<MultipartFile> imagenes) {
        int fallidas = 0;
        if (imagenes == null) {
            return fallidas;
        }
        // Al modificar, las nuevas imágenes se agregan después de las que ya tiene
        Integer ultimo = (producto.getIdProducto() == null) ? 0
                : productoImagenRepository.ultimoOrden(producto.getIdProducto());
        int orden = (ultimo == null) ? 0 : ultimo;
        String carpeta = "empresa-" + empresa.getIdEmpresa() + "/producto-" + producto.getIdProducto();
        for (MultipartFile imagen : imagenes) {
            if (imagen == null || imagen.isEmpty()) {
                continue; 
            }
            orden++;
            String tipo = imagen.getContentType();
            if (orden > MAX_IMAGENES || tipo == null || !tipo.startsWith("image/")) {
                fallidas++;
                continue;
            }
            try {
                String ruta = firebaseStorageService.uploadImage(imagen, carpeta, orden);
                ProductoImagen productoImagen = new ProductoImagen();
                productoImagen.setProducto(producto);
                productoImagen.setRutaImagen(ruta);
                productoImagen.setOrden(orden);
                productoImagenRepository.save(productoImagen);
                if (producto.getRutaImagen() == null) {
                    producto.setRutaImagen(ruta); 
                    productoRepository.save(producto);
                }
            } catch (IOException e) {
                log.warn("No se pudo subir la imagen {} del producto {}: {} | Causa: {}",
                        orden, producto.getIdProducto(), e.getMessage(),
                        (e.getCause() != null) ? e.getCause().toString() : "-", e);
                fallidas++;
            }
        }
        return fallidas;
    }
}
