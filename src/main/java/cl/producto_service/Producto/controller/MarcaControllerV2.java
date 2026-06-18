package cl.producto_service.Producto.controller;

import cl.producto_service.Producto.assemblers.MarcaModelAssembler;
import cl.producto_service.Producto.model.Marca;
import cl.producto_service.Producto.service.MarcaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v2/marcas")
@Tag(name = "Marcas HATEOAS", description = "Endpoints de marcas con Swagger y enlaces HATEOAS")
public class MarcaControllerV2 {

    private final MarcaService marcaService;
    private final MarcaModelAssembler assembler;

    public MarcaControllerV2(MarcaService marcaService, MarcaModelAssembler assembler) {
        this.marcaService = marcaService;
        this.assembler = assembler;
    }

    @GetMapping(produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Listar marcas con HATEOAS")
    public CollectionModel<EntityModel<Marca>> listarMarcas() {
        List<EntityModel<Marca>> marcas = marcaService.listar().stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(marcas,
                linkTo(methodOn(MarcaControllerV2.class).listarMarcas()).withSelfRel());
    }

    @PostMapping(produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Crear marca con HATEOAS")
    public ResponseEntity<?> guardarMarca(@Valid @RequestBody Marca marca, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Marca nuevaMarca = marcaService.guardar(marca);
        return ResponseEntity.status(HttpStatus.CREATED).body(assembler.toModel(nuevaMarca));
    }

    @PutMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Actualizar marca con HATEOAS")
    public ResponseEntity<?> actualizarMarca(@PathVariable Long id,
                                             @Valid @RequestBody Marca marca,
                                             BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errores = new HashMap<>();
            result.getFieldErrors().forEach(err -> errores.put(err.getField(), err.getDefaultMessage()));
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errores);
        }

        Marca marcaActualizada = marcaService.actualizar(id, marca);
        if (marcaActualizada == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Marca no encontrada con ID: " + id));
        }

        return ResponseEntity.ok(assembler.toModel(marcaActualizada));
    }

    @DeleteMapping(value = "/{id}", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Eliminar marca")
    public ResponseEntity<?> eliminarMarca(@PathVariable Long id) {
        boolean eliminado = marcaService.eliminar(id);

        if (!eliminado) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "No se puede eliminar. Marca no encontrada"));
        }

        return ResponseEntity.ok(Map.of("mensaje", "Marca eliminada correctamente"));
    }

    @GetMapping(value = "/buscar", produces = MediaTypes.HAL_JSON_VALUE)
    @Operation(summary = "Buscar marcas por nombre con HATEOAS")
    public CollectionModel<EntityModel<Marca>> buscarPorNombre(@RequestParam String nombre) {
        List<EntityModel<Marca>> marcas = marcaService.buscarPorNombre(nombre).stream()
                .map(assembler::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(marcas,
                linkTo(methodOn(MarcaControllerV2.class).buscarPorNombre(nombre)).withSelfRel(),
                linkTo(methodOn(MarcaControllerV2.class).listarMarcas()).withRel("marcas"));
    }
}
