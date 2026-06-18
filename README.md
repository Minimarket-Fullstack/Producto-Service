# Producto-Service
Microservicio encargado de la creación, búsqueda, actualización y eliminación de productos, categorías y marcas. Se comunica con proveedor-service para validar el proveedor asociado a cada producto.
## Puerto
```
8180
```
## Tecnologías
- Java 21
- Spring Boot
- Spring Data JPA
- MySQL
- Eureka Client
- Swagger/OpenAPI
- HATEOAS
- Mockito/JUnit
- Docker
- Railway

## Base de datos
```
db_minimarket
```
## Endpoints V1
```
GET /api/v1/productos
GET /api/v1/productos/{id}
GET /api/v1/productos/buscar
GET /api/v1/productos/categoria/{categoriaId}
GET /api/v1/productos/fecha
GET /api/v1/productos/vencimiento
POST /api/v1/productos
PUT /api/v1/productos/{id}
DELETE /api/v1/productos/{id}
GET /api/v1/categorias
POST /api/v1/categorias
GET /api/v1/marcas
POST /api/v1/marcas
```
## Endpoints V2 HATEOAS
```
GET /api/v2/productos
GET /api/v2/productos/{id}
GET /api/v2/productos/buscar
GET /api/v2/productos/categoria/{categoriaId}
GET /api/v2/productos/fecha
GET /api/v2/productos/vencimiento
POST /api/v2/productos
PUT /api/v2/productos/{id}
DELETE /api/v2/productos/{id}
GET /api/v2/categorias
GET /api/v2/marcas
```
## Swagger
```
http://localhost:8180/doc/swagger-ui.html
```
## Ejemplo JSON
```json
{
  "nombre": "Arroz",
  "descripcion": "Arroz grado 1 bolsa 1 kilo",
  "precio": 1500,
  "fechaIngreso": "2026-06-18",
  "fechaVencimiento": "2026-12-18",
  "categoriaId": 1,
  "marcaId": 1,
  "proveedorId": 1
}
```
## Ejecutar pruebas
```bash
mvn test
```
## Ejecutar localmente
```bash
mvn spring-boot:run
```
## Configuración Railway
```properties
server.port=${PORT:8180}
```
Variables recomendadas:

```properties
SPRING_DATASOURCE_URL=jdbc:mysql://HOST:PORT/railway?serverTimezone=UTC&allowPublicKeyRetrieval=true&useSSL=false
SPRING_DATASOURCE_USERNAME=TU_USUARIO
SPRING_DATASOURCE_PASSWORD=TU_PASSWORD
EUREKA_CLIENT_ENABLED=false
```
