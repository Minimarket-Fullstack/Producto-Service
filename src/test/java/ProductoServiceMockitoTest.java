import cl.producto_service.Producto.client.ProveedorClient;
import cl.producto_service.Producto.dto.ProductoRequestDTO;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import cl.producto_service.Producto.model.Categoria;
import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.model.Producto;
import cl.producto_service.Producto.repository.CategoriaRepository;
import cl.producto_service.Producto.repository.MarcaRepository;
import cl.producto_service.Producto.repository.ProductoRepository;
import cl.producto_service.Producto.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceMockitoTest {

    @Mock
    private ProductoRepository productoRepository;
    @Mock
    private CategoriaRepository categoriaRepository;
    @Mock
    private MarcaRepository marcaRepository;
    @Mock
    private ProveedorClient proveedorClient;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void obtenerTodos_deberiaRetornarProductos() {
        Categoria categoria = new Categoria(1L, "Abarrotes");
        Marca marca = new Marca(1L, "Marca Test");
        Producto producto = new Producto(1L, "Arroz", "Arroz grano largo", BigDecimal.valueOf(1200), LocalDate.now(), LocalDate.now().plusDays(30), categoria, marca, 1L);
        when(productoRepository.findAll()).thenReturn(List.of(producto));

        List<ProductoResponseDTO> resultado = productoService.obtenerTodos();

        assertEquals(1, resultado.size());
        assertEquals("Arroz", resultado.get(0).getNombre());
        verify(productoRepository).findAll();
    }

    @Test
    void guardar_deberiaGuardarProducto() {
        Categoria categoria = new Categoria(1L, "Abarrotes");
        Marca marca = new Marca(1L, "Marca Test");
        ProductoRequestDTO dto = new ProductoRequestDTO("Arroz", "Arroz grano largo", BigDecimal.valueOf(1200), LocalDate.now(), LocalDate.now().plusDays(30), 1L, 1L, 1L);
        Producto guardado = new Producto(1L, dto.getNombre(), dto.getDescripcion(), dto.getPrecio(), dto.getFechaIngreso(), dto.getFechaVencimiento(), categoria, marca, 1L);

        when(productoRepository.existsByNombreIgnoreCase("Arroz")).thenReturn(false);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(marcaRepository.findById(1L)).thenReturn(Optional.of(marca));
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        ProductoResponseDTO resultado = productoService.guardar(dto);

        assertEquals(1L, resultado.getId());
        assertEquals("Arroz", resultado.getNombre());
        verify(productoRepository).save(any(Producto.class));
    }

@Test
    void buscarPorId_deberiaRetornarProducto() {
        Categoria categoria = new Categoria(1L, "Abarrotes");
        Marca marca = new Marca(1L, "Marca Test");
        Producto producto = new Producto(1L, "Arroz", "Arroz grano largo", BigDecimal.valueOf(1200), LocalDate.now(), LocalDate.now().plusDays(30), categoria, marca, 1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        ProductoResponseDTO resultado = productoService.buscarPorId(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Arroz", resultado.getNombre());
        verify(productoRepository).findById(1L);
    }

    @Test
    void buscarPorId_deberiaLanzarExcepcionSiNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productoService.buscarPorId(99L));
        verify(productoRepository).findById(99L);
    }

    @Test
    void guardar_deberiaLanzarExcepcionSiNombreYaExiste() {
        ProductoRequestDTO dto = new ProductoRequestDTO("Arroz", "Arroz grano largo", BigDecimal.valueOf(1200), LocalDate.now(), LocalDate.now().plusDays(30), 1L, 1L, 1L);
        when(productoRepository.existsByNombreIgnoreCase("Arroz")).thenReturn(true);

        assertThrows(RuntimeException.class, () -> productoService.guardar(dto));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    void actualizar_deberiaModificarProducto() {
        Categoria categoria = new Categoria(1L, "Abarrotes");
        Marca marca = new Marca(1L, "Marca Test");
        Producto producto = new Producto(1L, "Arroz", "Arroz grano largo", BigDecimal.valueOf(1200), LocalDate.now(), LocalDate.now().plusDays(30), categoria, marca, 1L);
        ProductoRequestDTO dto = new ProductoRequestDTO("Fideos", "Fideos largos", BigDecimal.valueOf(990), LocalDate.now(), LocalDate.now().plusDays(60), 1L, 1L, 1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        when(marcaRepository.findById(1L)).thenReturn(Optional.of(marca));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoResponseDTO resultado = productoService.actualizar(1L, dto);

        assertEquals("Fideos", resultado.getNombre());
        assertEquals(BigDecimal.valueOf(990), resultado.getPrecio());
        verify(productoRepository).save(producto);
    }

    @Test
    void eliminar_deberiaRetornarTrueSiExiste() {
        when(productoRepository.existsById(1L)).thenReturn(true);

        boolean resultado = productoService.eliminar(1L);

        assertTrue(resultado);
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void eliminar_deberiaRetornarFalseSiNoExiste() {
        when(productoRepository.existsById(99L)).thenReturn(false);

        boolean resultado = productoService.eliminar(99L);

        assertFalse(resultado);
        verify(productoRepository, never()).deleteById(anyLong());
    }
}
