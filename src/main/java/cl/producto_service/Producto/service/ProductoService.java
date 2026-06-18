package cl.producto_service.Producto.service;

import cl.producto_service.Producto.client.ProveedorClient;
import cl.producto_service.Producto.dto.ProductoRequestDTO;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import cl.producto_service.Producto.dto.ProveedorDTO;
import cl.producto_service.Producto.model.Categoria;
import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.model.Producto;
import cl.producto_service.Producto.repository.CategoriaRepository;
import cl.producto_service.Producto.repository.MarcaRepository;
import cl.producto_service.Producto.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Transactional
@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private ProveedorClient proveedorClient;

    public List<ProductoResponseDTO> obtenerTodos() {
        return productoRepository.findAll()
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public ProductoResponseDTO buscarPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con ID: " + id));
        return convertirAResponseDTO(producto);
    }

    public ProductoResponseDTO guardar(ProductoRequestDTO dto) {
        if (productoRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new RuntimeException("El nombre del producto '" + dto.getNombre() + "' ya existe.");
        }

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException(
                        "Categoría no creada. Primero debes crear una categoría con ID: " + dto.getCategoriaId()
                ));

        Marca marca = marcaRepository.findById(dto.getMarcaId())
                .orElseThrow(() -> new RuntimeException(
                        "Marca no creada. Primero debes crear una marca con ID: " + dto.getMarcaId()
                ));

        proveedorClient.obtenerProveedorPorId(dto.getProveedorId());

        Producto producto = new Producto();
        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setFechaIngreso(dto.getFechaIngreso());
        producto.setFechaVencimiento(dto.getFechaVencimiento());
        producto.setCategoria(categoria);
        producto.setMarca(marca);
        producto.setProveedorId(dto.getProveedorId());

        Producto guardado = productoRepository.save(producto);
        return convertirAResponseDTO(guardado);
    }

    public ProductoResponseDTO actualizar(Long id, ProductoRequestDTO dto) {
        Producto productoViejo = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se encontró el producto con ID: " + id));

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new RuntimeException(
                        "Categoría no creada. Primero debes crear una categoría con ID: " + dto.getCategoriaId()
                ));

        Marca marca = marcaRepository.findById(dto.getMarcaId())
                .orElseThrow(() -> new RuntimeException(
                        "Marca no creada. Primero debes crear una marca con ID: " + dto.getMarcaId()
                ));

        proveedorClient.obtenerProveedorPorId(dto.getProveedorId());

        productoViejo.setNombre(dto.getNombre());
        productoViejo.setDescripcion(dto.getDescripcion());
        productoViejo.setPrecio(dto.getPrecio());
        productoViejo.setFechaIngreso(dto.getFechaIngreso());
        productoViejo.setFechaVencimiento(dto.getFechaVencimiento());
        productoViejo.setCategoria(categoria);
        productoViejo.setMarca(marca);
        productoViejo.setProveedorId(dto.getProveedorId());

        Producto actualizado = productoRepository.save(productoViejo);
        return convertirAResponseDTO(actualizado);
    }

    public boolean eliminar(Long id) {
        if (productoRepository.existsById(id)) {
            productoRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<ProductoResponseDTO> buscarPorNombre(String nombre) {
        return productoRepository.findByNombre(nombre)
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> buscarPorVencimientoAntesDe(LocalDate fecha) {
        return productoRepository.findByFechaVencimientoBefore(fecha)
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> buscarPorFechaIngreso(LocalDate fecha) {
        return productoRepository.findByFechaIngreso(fecha)
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    public List<ProductoResponseDTO> buscarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId)
                .stream()
                .map(this::convertirAResponseDTO)
                .collect(Collectors.toList());
    }

    private ProductoResponseDTO convertirAResponseDTO(Producto producto) {
        ProveedorDTO proveedor = null;
        try {
            proveedor = proveedorClient.obtenerProveedorPorId(producto.getProveedorId());
        } catch (Exception e) {
            proveedor = null;
        }

        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getFechaIngreso(),
                producto.getFechaVencimiento(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                producto.getMarca().getId(),
                producto.getMarca().getNombre(),
                producto.getProveedorId(),
                proveedor
        );
    }
}
