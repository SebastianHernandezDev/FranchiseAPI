# Franchise API

API REST para la gestión de franquicias, sucursales y productos desarrollada con Spring Boot y arquitectura reactiva.

## Descripción

Este proyecto implementa una API para manejar la estructura de franquicias, donde cada franquicia contiene múltiples sucursales y cada sucursal ofrece una variedad de productos con gestión de inventario. La aplicación utiliza **persistencia real en MongoDB Atlas** o local, configurable mediante variables de entorno y permite levantarse con **Docker y Docker Compose (IaC básico)**.

## Tecnologías

- Java 21
- Spring Boot 3.5.8
- Spring WebFlux (Programación Reactiva)
- MongoDB Reactive (Atlas o local)
- Maven
- Lombok
- Docker

## Requisitos Previos

- JDK 21 o superior
- Maven 3.6 o superior
- MongoDB 4.4 o superior (Atlas o local)
- Docker (opcional)

## Estructura del Proyecto

franchise-api/
├── src/
│ ├── main/
│ │ ├── java/com/sebastian/franchiseapi/
│ │ │ ├── controller/ # Controladores REST
│ │ │ ├── service/ # Lógica de negocio
│ │ │ ├── repository/ # Capa de persistencia
│ │ │ ├── model/ # Entidades y DTOs
│ │ │ └── FranchiseApiApplication.java
│ │ └── resources/
│ │ └── application.yaml
│ └── test/ # Tests unitarios
├── Dockerfile
├── docker-compose.yml
└── pom.xml

yaml
Copy code

## Configuración

### Base de Datos

Configurar la conexión a MongoDB en `application.yaml` o mediante `.env` para producción/Atlas:

```yaml
spring:
  data:
    mongodb:
      uri: ${SPRING_DATA_MONGODB_URI}
server:
  port: ${SPRING_PORT:8080}
Ejemplo .env para MongoDB Atlas:

env
Copy code
SPRING_DATA_MONGODB_URI=mongodb+srv://usuario:password@franchisecluster.aqcabqb.mongodb.net/franchiseDB?retryWrites=true&w=majority
SPRING_PORT=8080
Variables de Entorno
SPRING_DATA_MONGODB_URI: URI de conexión a MongoDB (Atlas o local)

SPRING_PORT: Puerto del servidor (por defecto: 8080)

Instalación
Desarrollo Local
Clonar el repositorio

Configurar la conexión a MongoDB en application.yaml o .env

Compilar el proyecto:

bash
Copy code
mvn clean install
Ejecutar la aplicación:

bash
Copy code
mvn spring-boot:run
La aplicación estará disponible en http://localhost:8080

Docker
Construir la imagen:

bash
Copy code
docker build -t franchise-api .
Ejecutar el contenedor:

bash
Copy code
docker run -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb+srv://usuario:password@franchisecluster.aqcabqb.mongodb.net/franchiseDB?retryWrites=true&w=majority \
  franchise-api
Modelo de Datos
Franchise (Franquicia)
id: Identificador único

name: Nombre de la franquicia

Branch (Sucursal)
id: Identificador único

name: Nombre de la sucursal

franchiseId: Referencia a la franquicia

Product (Producto)
id: Identificador único

name: Nombre del producto

stock: Cantidad en inventario

branchId: Referencia a la sucursal

Endpoints
Franquicias
Crear franquicia
bash
Copy code
POST /franchises
Content-Type: application/json

{
  "name": "McDonalds"
}
Actualizar nombre de franquicia
bash
Copy code
PUT /franchises/{id}/name?name=NuevoNombre
Obtener productos con mayor stock por sucursal
bash
Copy code
GET /franchises/{id}/top-products-by-branch
Sucursales
Crear sucursal
bash
Copy code
POST /branches
Content-Type: application/json

{
  "name": "Sucursal Norte",
  "franchiseId": "franchise-id"
}
Actualizar nombre de sucursal
bash
Copy code
PUT /branches/{id}/name?name=NuevoNombre
Productos
Crear producto
bash
Copy code
POST /products
Content-Type: application/json

{
  "name": "Hamburguesa",
  "stock": 50,
  "branchId": "branch-id"
}
Obtener producto por ID
bash
Copy code
GET /products/{id}
Obtener productos por sucursal
bash
Copy code
GET /products/branch/{branchId}
Obtener producto con mayor stock por sucursal
bash
Copy code
GET /products/branch/{branchId}/top
Actualizar stock de producto
bash
Copy code
PUT /products/{id}/stock?stock=100
Actualizar nombre de producto
bash
Copy code
PUT /products/{id}/name?name=NuevoNombre
Eliminar producto
bash
Copy code
DELETE /products/{id}
Respuestas
ProductWithBranchDTO
json
Copy code
[
  {
    "productId": "product-123",
    "productName": "Hamburguesa",
    "stock": 100,
    "branchId": "branch-456",
    "branchName": "Sucursal Norte"
  }
]
Testing
Ejecutar todos los tests:

bash
Copy code
mvn test
Incluye tests unitarios para todas las capas de servicio utilizando JUnit 5, Mockito y StepVerifier para testing reactivo.

Programación Reactiva
Todos los endpoints retornan Mono<T> para operaciones con un resultado

Retornan Flux<T> para operaciones con múltiples resultados

Utiliza operadores reactivos como flatMap, sort, filter para transformaciones de datos

Despliegue
Docker Compose
Ejemplo para levantar API y MongoDB local:

yaml
Copy code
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
IaC (Infrastructure as Code)
Este proyecto utiliza IaC básico:

Dockerfile: define la imagen de la API

docker-compose.yml: define servicios y dependencias (MongoDB + API)

.env: variables de entorno para separar credenciales y configuraciones

Permite levantar la aplicación y la base de datos de forma reproducible, versionando la infraestructura junto con el código.

Arquitectura
Controller: Maneja las peticiones HTTP y valida la entrada

Service: Contiene la lógica de negocio

Repository: Acceso a datos mediante ReactiveMongoRepository

Model: Define las entidades de dominio y DTOs

Consideraciones
La aplicación está configurada para ejecutarse en modo reactivo

MongoDB debe estar configurado con autenticación habilitada (Atlas o local)

Los IDs se generan automáticamente por MongoDB

Relaciones entre entidades se manejan mediante referencias (IDs)

Licencia
Este proyecto es una prueba técnica y no tiene licencia específica.

Autor
Sebastian Hernandez# Franchise.API
