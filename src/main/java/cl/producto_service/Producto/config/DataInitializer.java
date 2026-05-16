package cl.producto_service.Producto.config;

import cl.producto_service.Producto.client.ProveedorClient;
import cl.producto_service.Producto.model.Categoria;
import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.model.Producto;
import cl.producto_service.Producto.repository.CategoriaRepository;
import cl.producto_service.Producto.repository.MarcaRepository;
import cl.producto_service.Producto.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final ProveedorClient proveedorClient;

    public DataInitializer(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           MarcaRepository marcaRepository,
                           ProveedorClient proveedorClient) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.marcaRepository = marcaRepository;
        this.proveedorClient = proveedorClient;
    }

    @Override
    public void run(String... args) {

        if (productoRepository.count() > 0) {
            System.out.println(">>> DataInitializer: La BD ya tiene productos, se omite la carga inicial");
            return;
        }

        System.out.println(">>> DataInitializer: BD vacía detectada, insertando categorías, marcas y productos de prueba...");

        Categoria alimentos = categoriaRepository.save(new Categoria(null, "Alimentos"));
        Categoria lacteos = categoriaRepository.save(new Categoria(null, "Lácteos"));
        Categoria bebidas = categoriaRepository.save(new Categoria(null, "Bebidas"));
        Categoria snacks = categoriaRepository.save(new Categoria(null, "Snacks"));
        Categoria aseo = categoriaRepository.save(new Categoria(null, "Aseo"));

        Marca lider = marcaRepository.save(new Marca(null, "Lider"));
        Marca soprole = marcaRepository.save(new Marca(null, "Soprole"));
        Marca cocaCola = marcaRepository.save(new Marca(null, "Coca Cola"));
        Marca evercrisp = marcaRepository.save(new Marca(null, "Evercrisp"));
        Marca virutex = marcaRepository.save(new Marca(null, "Virutex"));

        crearProducto(
                "Arroz",
                "Arroz grado 1 bolsa 1 kilo",
                new BigDecimal("1500"),
                LocalDate.now(),
                LocalDate.of(2026, 12, 31),
                alimentos,
                lider,
                1L
        );

        crearProducto(
                "Azúcar",
                "Azúcar blanca bolsa 1 kilo",
                new BigDecimal("1300"),
                LocalDate.now(),
                LocalDate.of(2026, 11, 30),
                alimentos,
                lider,
                2L
        );

        crearProducto(
                "Leche Entera",
                "Leche entera caja 1 litro",
                new BigDecimal("1200"),
                LocalDate.now(),
                LocalDate.of(2026, 8, 30),
                lacteos,
                soprole,
                3L
        );

        crearProducto(
                "Bebida Cola",
                "Bebida cola 1.5 litros",
                new BigDecimal("1800"),
                LocalDate.now(),
                LocalDate.of(2026, 10, 15),
                bebidas,
                cocaCola,
                4L
        );

        crearProducto(
                "Papas Fritas",
                "Papas fritas bolsa familiar",
                new BigDecimal("2200"),
                LocalDate.now(),
                LocalDate.of(2026, 7, 20),
                snacks,
                evercrisp,
                5L
        );

        crearProducto(
                "Detergente",
                "Detergente líquido 1 litro",
                new BigDecimal("3500"),
                LocalDate.now(),
                LocalDate.of(2027, 1, 15),
                aseo,
                virutex,
                6L
        );

        System.out.println(">>> DataInitializer: Carga finalizada. " + productoRepository.count() + " productos insertados correctamente.");
    }

    private void crearProducto(String nombre,
                               String descripcion,
                               BigDecimal precio,
                               LocalDate fechaIngreso,
                               LocalDate fechaVencimiento,
                               Categoria categoria,
                               Marca marca,
                               Long proveedorId) {

        try {
            proveedorClient.obtenerProveedorPorId(proveedorId);
        } catch (Exception e) {
            System.out.println(">>> DataInitializer: No se pudo crear " + nombre +
                    " porque no existe el proveedor con ID: " + proveedorId);
            return;
        }

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setFechaIngreso(fechaIngreso);
        producto.setFechaVencimiento(fechaVencimiento);
        producto.setCategoria(categoria);
        producto.setMarca(marca);
        producto.setProveedorId(proveedorId);

        productoRepository.save(producto);
    }
}