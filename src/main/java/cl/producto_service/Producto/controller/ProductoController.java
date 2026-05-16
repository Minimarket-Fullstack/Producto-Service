package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.dto.ProductoRequestDTO;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import cl.producto_service.Producto.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> listarProductos() {
        return ResponseEntity.ok(productoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> buscarProductoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<?> guardarProducto(@Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO newProducto = productoService.guardar(productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto creado exitosamente");
        respuesta.put("producto", newProducto);

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarProducto(@PathVariable Long id,
                                                @Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO productoUpdate = productoService.actualizar(id, productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto actualizado exitosamente");
        respuesta.put("producto", productoUpdate);

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        boolean eliminado = productoService.eliminar(id);

        if (!eliminado) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "No se puede eliminar. Producto no encontrado");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        Map<String, String> resp = new HashMap<>();
        resp.put("mensaje", "Producto eliminado correctamente");
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(productoService.buscarPorCategoria(categoriaId));
    }

    @GetMapping("/fecha")
    public ResponseEntity<List<ProductoResponseDTO>> buscarPorFecha(@RequestParam LocalDate fecha) {
        return ResponseEntity.ok(productoService.buscarPorFechaIngreso(fecha));
    }

    @GetMapping("/vencimiento")
    public ResponseEntity<List<ProductoResponseDTO>> buscarVencimiento(@RequestParam LocalDate fecha) {
        return ResponseEntity.ok(productoService.buscarPorVencimientoAntesDe(fecha));
    }
}
