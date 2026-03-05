# 🛍️ Product Catalog API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.11-brightgreen?logo=springboot)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?logo=postgresql)
![Redis](https://img.shields.io/badge/Redis-7-red?logo=redis)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![License](https://img.shields.io/badge/license-MIT-green)

API REST para gestión de catálogo de productos con búsqueda avanzada, filtros y caché — construida como parte de un portafolio de microservicios e-commerce.

---

## 📐 Arquitectura

```
┌─────────────┐     ┌──────────────────────────────────────────┐
│   Cliente   │────▶│           Spring Boot App                │
│  (Postman)  │     │                                          │
└─────────────┘     │  ┌─────────────┐   ┌─────────────────┐  │
                    │  │  Controller │──▶│    Service      │  │
                    │  └─────────────┘   └────────┬────────┘  │
                    │                             │            │
                    │                    ┌────────▼────────┐  │
                    │                    │   Repository    │  │
                    │                    └────────┬────────┘  │
                    └─────────────────────────────┼───────────┘
                                                  │
                              ┌───────────────────┼──────────────┐
                              │                   │              │
                      ┌───────▼──────┐   ┌────────▼──────┐      │
                      │  PostgreSQL  │   │     Redis     │      │
                      │  (primaria)  │   │    (caché)    │      │
                      └──────────────┘   └───────────────┘      │
```

### Patrones utilizados
- **Arquitectura en capas** — Controller → Service → Repository
- **DTO Pattern** — separa los contratos de la API del modelo de dominio
- **Cache-Aside** — Redis cachea resultados de búsquedas frecuentes
- **Global Exception Handling** — manejo centralizado de errores con `@ControllerAdvice`

---

## 🧰 Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 21 | Lenguaje principal |
| Spring Boot | 3.5.11 | Framework web |
| Spring Data JPA | 3.5 | Acceso a base de datos |
| Spring Validation | 3.5 | Validación de entradas |
| PostgreSQL | 16 | Base de datos principal |
| Redis | 7 | Caché |
| Docker Compose | v2 | Entorno local |
| Lombok | 1.18 | Reducir código repetitivo |

---

## 📋 Endpoints

### Productos

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/v1/products` | Listar todos los productos (paginado) |
| `GET` | `/api/v1/products/{id}` | Obtener producto por ID |
| `GET` | `/api/v1/products?name=iphone` | Buscar por nombre |
| `GET` | `/api/v1/products?category=electronics` | Filtrar por categoría |
| `GET` | `/api/v1/products?minPrice=100&maxPrice=500` | Filtrar por precio |
| `POST` | `/api/v1/products` | Crear producto |
| `PUT` | `/api/v1/products/{id}` | Actualizar producto |
| `DELETE` | `/api/v1/products/{id}` | Eliminar producto |

### Health

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/actuator/health` | Estado de la aplicación |

---

## 📨 Ejemplos de uso

### Crear un producto
```http
POST /api/v1/products
Content-Type: application/json

{
  "name": "iPhone 15",
  "description": "Smartphone Apple 128GB",
  "price": 999.99,
  "stock": 50,
  "category": "electronics",
  "imageUrl": "https://example.com/iphone15.jpg"
}
```

**Respuesta exitosa `201 Created`:**
```json
{
  "id": 1,
  "name": "iPhone 15",
  "description": "Smartphone Apple 128GB",
  "price": 999.99,
  "stock": 50,
  "category": "electronics",
  "imageUrl": "https://example.com/iphone15.jpg",
  "createdAt": "2026-03-05T00:00:00",
  "updatedAt": "2026-03-05T00:00:00"
}
```

### Buscar productos con filtros
```http
GET /api/v1/products?category=electronics&minPrice=500&maxPrice=1500
```

### Actualizar un producto
```http
PUT /api/v1/products/1
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "description": "Smartphone Apple 256GB Titanio",
  "price": 1199.99,
  "stock": 25,
  "category": "electronics",
  "imageUrl": "https://example.com/iphone15pro.jpg"
}
```

### Errores de validación `400 Bad Request`
```http
POST /api/v1/products
Content-Type: application/json

{
  "name": "",
  "price": -50
}
```
```json
{
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "name": "Name is required",
    "price": "Price must be greater than 0",
    "stock": "Stock is required",
    "category": "Category is required"
  }
}
```

### Producto no encontrado `404 Not Found`
```http
GET /api/v1/products/9999
```
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 9999"
}
```

---

## ⚡ Instalación

### Prerrequisitos
- Java 21
- Maven
- Docker Desktop

### Paso 1 — Clona el repositorio
```bash
git clone https://github.com/DiegoMunoz212/product-catalog-api.git
cd product-catalog-api
```

### Paso 2 — Levanta PostgreSQL y Redis con Docker
```bash
docker compose up -d
```

Verifica que estén corriendo:
```bash
docker compose ps
```

Debes ver:
```
NAME               STATUS
catalog-postgres   Up
catalog-redis      Up
```

### Paso 3 — Corre la aplicación
```bash
./mvnw spring-boot:run
```

### Paso 4 — Verifica que funciona
```bash
curl http://localhost:8080/actuator/health
```

Respuesta esperada:
```json
{ "status": "UP" }
```

---

## 🐳 Correr con Docker Compose

```bash
# Levantar todos los servicios
docker compose up -d

# Ver logs en tiempo real
docker compose logs -f

# Detener todos los servicios
docker compose down

# Detener y eliminar volúmenes (borra datos de la BD)
docker compose down -v
```

### Servicios incluidos

| Servicio | Puerto | Descripción |
|----------|--------|-------------|
| `app` | `8080` | Spring Boot API |
| `postgres` | `5432` | Base de datos PostgreSQL |
| `redis` | `6379` | Caché Redis |

---

## 🗂️ Estructura del proyecto

```
product-catalog-api/
├── src/
│   ├── main/
│   │   ├── java/com/portfolio/catalog/
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java      # Endpoints REST
│   │   │   ├── service/
│   │   │   │   └── ProductService.java         # Lógica de negocio
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java      # Acceso a datos
│   │   │   ├── model/
│   │   │   │   └── Product.java                # Entidad JPA
│   │   │   ├── dto/
│   │   │   │   ├── ProductRequest.java         # Datos de entrada
│   │   │   │   └── ProductResponse.java        # Datos de salida
│   │   │   ├── exception/
│   │   │   │   ├── ProductNotFoundException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── config/
│   │   │   │   └── CacheConfig.java            # Configuración Redis
│   │   │   └── ProductCatalogApiApplication.java
│   │   └── resources/
│   │       └── application.yml                 # Configuración
│   └── test/
├── docker-compose.yml
├── Dockerfile
└── README.md
```

---

## 🔗 Proyectos relacionados

- [🛒 Order Service](https://github.com/DiegoMunoz212/order-service) — Servicio de órdenes con Kafka y MongoDB
- [🔐 Auth Gateway](https://github.com/DiegoMunoz212/auth-gateway) — Gateway con JWT y Kubernetes
