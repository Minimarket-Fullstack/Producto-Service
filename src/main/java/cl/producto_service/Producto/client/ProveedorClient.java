package cl.producto_service.Producto.client;

import cl.producto_service.Producto.dto.ProveedorDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
public class ProveedorClient {

    @Value("${proveedor.service.url}")
    private String proveedorServiceUrl;

    public ProveedorDTO obtenerProveedorPorId(Long id) {
        try {
            return WebClient.create(proveedorServiceUrl)
                    .get()
                    .uri("/{id}", id)
                    .retrieve()
                    .bodyToMono(ProveedorDTO.class)
                    .block();
        } catch (WebClientResponseException.NotFound e) {
            throw new RuntimeException("Proveedor no creado. Primero debes crear un proveedor con ID: " + id);
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error al consultar el proveedor con ID: " + id);
        } catch (Exception e) {
            throw new RuntimeException("No se pudo conectar con el microservicio de proveedor");
        }
    }
}
