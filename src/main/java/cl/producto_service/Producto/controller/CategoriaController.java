package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.model.Categoria;
import cl.producto_service.Producto.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/categorias", "/api/categorias"})
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<?> listarCategorias() {
        try {
            List<Categoria> categorias = categoriaService.obtenerTodas();
            return ResponseEntity.ok(categorias);
        } catch (Exception e) {
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("error", "Error al obtener la lista de categorías");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuesta);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarPorId(@PathVariable Long id) {
        Categoria categoria = categoriaService.buscarPorId(id);
        if (categoria == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Categoría no encontrada");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(categoria);
    }

    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorNombre(@RequestParam String nombre) {
        try {
            List<Categoria> categorias = categoriaService.buscarPorNombre(nombre);
            return ResponseEntity.ok(categorias);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    public ResponseEntity<?> guardarCategoria(@Valid @RequestBody Categoria categoria, BindingResult result) {
        try {
            if (result.hasErrors()) {
                Map<String, String> errores = new HashMap<>();
                result.getFieldErrors().forEach(err ->
                        errores.put(err.getField(), err.getDefaultMessage()));
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
            }

            Categoria nueva = categoriaService.guardar(categoria);
            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);

        } catch (RuntimeException e) {
            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCategoria(@PathVariable Long id,
                                                 @Valid @RequestBody Categoria categoria,
                                                 BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err ->
                    errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Categoria actualizada = categoriaService.actualizar(id, categoria);
        if (actualizada == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "No se encontró la categoría con ID: " + id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCategoria(@PathVariable Long id) {
        try {
            boolean eliminado = categoriaService.eliminar(id);
            if (!eliminado) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Categoría no encontrada para eliminar");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }
            Map<String, String> resp = new HashMap<>();
            resp.put("mensaje", "Categoría eliminada con éxito");
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            Map<String, String> resp = new HashMap<>();
            resp.put("error", "No se puede eliminar: esta categoría está siendo usada por productos");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(resp);
        }
    }

}
