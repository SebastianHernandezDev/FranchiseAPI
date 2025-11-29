# Franchise API

API REST para la gestión de franquicias, sucursales y productos desarrollada con Spring Boot y arquitectura reactiva.

## Descripción

Este proyecto implementa una API para manejar la estructura de franquicias, donde cada franquicia contiene múltiples sucursales y cada sucursal ofrece una variedad de productos con gestión de inventario.

## Tecnologías

- Java 21
- Spring Boot 3.5.8
- Spring WebFlux (Programación Reactiva)
- MongoDB Reactive
- Maven
- Lombok
- Docker

## Requisitos Previos

- JDK 21 o superior
- Maven 3.6 o superior
- MongoDB 4.4 o superior
- Docker (opcional)

## Estructura del Proyecto

```
franchise-api/
├── src/
│   ├── main/
│   │   ├── java/com/sebastian/franchiseapi/
│   │   │   ├── controller/      # Controladores REST
│   │   │   ├── service/         # Lógica de negocio
│   │   │   ├── repository/      # Capa de persistencia
│   │   │   ├── model/           # Entidades y DTOs
│   │   │   └── FranchiseApiApplication.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/                    # Tests unitarios
├── Dockerfile
└── pom.xml
```

## Configuración

### Base de Datos

Configurar la conexión a MongoDB en `application.yaml`:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://admin:password@localhost:27017/franchiseDB?authSource=admin
```

### Variables de Entorno

Puede configurarse mediante variables de entorno:

- `SPRING_DATA_MONGODB_URI`: URI de conexión a MongoDB
- `SERVER_PORT`: Puerto del servidor (por defecto: 8080)

## Instalación

### Desarrollo Local

1. Clonar el repositorio
2. Configurar la conexión a MongoDB en `application.yaml`
3. Compilar el proyecto:

```bash
mvn clean install
```

4. Ejecutar la aplicación:

```bash
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

### Docker

1. Construir la imagen:

```bash
docker build -t franchise-api .
```

2. Ejecutar el contenedor:

```bash
docker run -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/franchiseDB \
  franchise-api
```

## Modelo de Datos

### Franchise (Franquicia)
- `id`: Identificador único
- `name`: Nombre de la franquicia

### Branch (Sucursal)
- `id`: Identificador único
- `name`: Nombre de la sucursal
- `franchiseId`: Referencia a la franquicia

### Product (Producto)
- `id`: Identificador único
- `name`: Nombre del producto
- `stock`: Cantidad en inventario
- `branchId`: Referencia a la sucursal

## Endpoints

### Franquicias

#### Crear franquicia
```
POST /franchises
Content-Type: application/json

{
  "name": "McDonalds"
}
```

#### Actualizar nombre de franquicia
```
PUT /franchises/{id}/name?name=NuevoNombre
```

#### Obtener productos con mayor stock por sucursal
```
GET /franchises/{id}/top-products-by-branch
```

Retorna una lista de productos con mayor stock de cada sucursal perteneciente a la franquicia.

### Sucursales

#### Crear sucursal
```
POST /branches
Content-Type: application/json

{
  "name": "Sucursal Norte",
  "franchiseId": "franchise-id"
}
```

#### Actualizar nombre de sucursal
```
PUT /branches/{id}/name?name=NuevoNombre
```

### Productos

#### Crear producto
```
POST /products
Content-Type: application/json

{
  "name": "Hamburguesa",
  "stock": 50,
  "branchId": "branch-id"
}
```

#### Obtener producto por ID
```
GET /products/{id}
```

#### Obtener productos por sucursal
```
GET /products/branch/{branchId}
```

#### Obtener producto con mayor stock por sucursal
```
GET /products/branch/{branchId}/top
```

#### Actualizar stock de producto
```
PUT /products/{id}/stock?stock=100
```

#### Actualizar nombre de producto
```
PUT /products/{id}/name?name=NuevoNombre
```

#### Eliminar producto
```
DELETE /products/{id}
```

## Respuestas

### ProductWithBranchDTO

Estructura retornada por el endpoint de productos con mayor stock por sucursal:

```json
[
  {
    "productId": "product-123",
    "productName": "Hamburguesa",
    "stock": 100,
    "branchId": "branch-456",
    "branchName": "Sucursal Norte"
  }
]
```

## Testing

Ejecutar todos los tests:

```bash
mvn test
```

El proyecto incluye tests unitarios para todas las capas de servicio utilizando JUnit 5, Mockito y StepVerifier para testing reactivo.

## Programación Reactiva

La aplicación utiliza Spring WebFlux para programación reactiva no bloqueante:

- Todos los endpoints retornan `Mono<T>` para operaciones con un resultado
- Retornan `Flux<T>` para operaciones con múltiples resultados
- Utiliza operadores reactivos como `flatMap`, `sort`, `filter` para transformaciones de datos

## Despliegue

### Docker Compose

Ejemplo de configuración para despliegue con Docker Compose:

```yaml
version: '3.8'
services:
  api:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_DATA_MONGODB_URI=mongodb://mongo:27017/franchiseDB
    depends_on:
      - mongo
  
  mongo:
    image: mongo:latest
    ports:
      - "27017:27017"
    environment:
      - MONGO_INITDB_ROOT_USERNAME=admin
      - MONGO_INITDB_ROOT_PASSWORD=password
```

## Arquitectura

La aplicación sigue una arquitectura en capas:

- **Controller**: Maneja las peticiones HTTP y valida la entrada
- **Service**: Contiene la lógica de negocio
- **Repository**: Abstrae el acceso a datos mediante ReactiveMongoRepository
- **Model**: Define las entidades de dominio y DTOs

## Consideraciones

- La aplicación está configurada para ejecutarse en modo reactivo
- MongoDB debe estar configurado con autenticación habilitada
- Los IDs se generan automáticamente por MongoDB
- Las relaciones entre entidades se manejan mediante referencias (IDs)

## Licencia

Este proyecto es una prueba técnica y no tiene licencia específica.

## Autor

Sebastian Hernandez

