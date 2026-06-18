package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.assemblers.ProductoModelAssembler;
import cl.producto_service.Producto.dto.ProductoRequestDTO;
import cl.producto_service.Producto.dto.ProductoResponseDTO;
import cl.producto_service.Producto.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v2/productos")
@Tag(name = "Productos HATEOAS", description = "Endpoints de productos con enlaces HATEOAS")
public class ProductoControllerV2 {

    private final ProductoService productoService;
    private final ProductoModelAssembler assembler;

    public ProductoControllerV2(ProductoService productoService, ProductoModelAssembler assembler) {
        this.productoService = productoService;
        this.assembler = assembler;
    }

    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar productos con HATEOAS")
    public CollectionModel<EntityModel<ProductoResponseDTO>> listarProductos() {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.obtenerTodos().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withSelfRel());
    }

    @GetMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar producto por ID con HATEOAS")
    public EntityModel<ProductoResponseDTO> buscarProductoPorId(@PathVariable Long id) {
        return assembler.toModel(productoService.buscarPorId(id));
    }

    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Crear producto con HATEOAS")
    public ResponseEntity<Map<String, Object>> guardarProducto(@Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO nuevoProducto = productoService.guardar(productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto creado exitosamente");
        respuesta.put("producto", assembler.toModel(nuevoProducto));

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Actualizar producto con HATEOAS")
    public ResponseEntity<Map<String, Object>> actualizarProducto(@PathVariable Long id,
                                                                  @Valid @RequestBody ProductoRequestDTO productoDTO) {
        ProductoResponseDTO productoActualizado = productoService.actualizar(id, productoDTO);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("mensaje", "Producto actualizado exitosamente");
        respuesta.put("producto", assembler.toModel(productoActualizado));

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Eliminar producto")
    public ResponseEntity<Map<String, String>> eliminarProducto(@PathVariable Long id) {
        boolean eliminado = productoService.eliminar(id);

        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se puede eliminar. Producto no encontrado"));
        }

        return ResponseEntity.ok(Map.of("mensaje", "Producto eliminado correctamente"));
    }

    @GetMapping(value = "/buscar", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar productos por nombre con HATEOAS")
    public CollectionModel<EntityModel<ProductoResponseDTO>> buscarPorNombre(@RequestParam String nombre) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorNombre(nombre).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoControllerV2.class).buscarPorNombre(nombre)).withSelfRel(),
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withRel("productos"));
    }

    @GetMapping(value = "/categoria/{categoriaId}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar productos por categoría con HATEOAS")
    public CollectionModel<EntityModel<ProductoResponseDTO>> buscarPorCategoria(@PathVariable Long categoriaId) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorCategoria(categoriaId).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoControllerV2.class).buscarPorCategoria(categoriaId)).withSelfRel(),
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withRel("productos"));
    }

    @GetMapping(value = "/fecha", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar productos por fecha de ingreso con HATEOAS")
    public CollectionModel<EntityModel<ProductoResponseDTO>> buscarPorFecha(@RequestParam LocalDate fecha) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorFechaIngreso(fecha).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoControllerV2.class).buscarPorFecha(fecha)).withSelfRel(),
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withRel("productos"));
    }

    @GetMapping(value = "/vencimiento", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar productos por fecha de vencimiento con HATEOAS")
    public CollectionModel<EntityModel<ProductoResponseDTO>> buscarVencimiento(@RequestParam LocalDate fecha) {
        List<EntityModel<ProductoResponseDTO>> productos = productoService.buscarPorVencimientoAntesDe(fecha).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());
        return CollectionModel.of(productos,
                linkTo(methodOn(ProductoControllerV2.class).buscarVencimiento(fecha)).withSelfRel(),
                linkTo(methodOn(ProductoControllerV2.class).listarProductos()).withRel("productos"));
    }
}
