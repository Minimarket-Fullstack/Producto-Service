package cl.producto_service.Producto.assemblers;

import cl.producto_service.Producto.controller.MarcaControllerV2;
import cl.producto_service.Producto.model.Marca;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MarcaModelAssembler implements RepresentationModelAssembler<Marca, EntityModel<Marca>> {

    @Override
    public EntityModel<Marca> toModel(Marca marca) {
        return EntityModel.of(marca,
                linkTo(methodOn(MarcaControllerV2.class).listarMarcas()).withRel("marcas"),
                linkTo(methodOn(MarcaControllerV2.class).buscarPorNombre(marca.getNombre())).withRel("marcas-por-nombre"));
    }
}
