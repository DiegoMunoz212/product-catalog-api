package com.portfolio.catalog.controller;

import com.portfolio.catalog.dto.ProductRequest;
import com.portfolio.catalog.dto.ProductResponse;
import com.portfolio.catalog.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

// @RestController indica que esta clase maneja peticiones HTTP
// y devuelve JSON automáticamente (combina @Controller + @ResponseBody)
@RestController

// @RequestMapping define la ruta base para todos los endpoints de esta clase
// Todos los endpoints empezarán con /api/v1/products
// El "v1" es buena práctica para versionar la API
@RequestMapping("/api/v1/products")

// Inyección del Service por constructor gracias a Lombok
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // @GetMapping maneja peticiones HTTP GET
    // Endpoint: GET /api/v1/products
    // Parámetros opcionales de búsqueda: ?name=iphone&category=electronics&minPrice=100
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> searchProducts(
            // @RequestParam(required = false) hace el parámetro opcional
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            // @PageableDefault define valores por defecto para la paginación
            // size = 10 devuelve 10 productos por página
            // sort = "name" ordena por nombre por defecto
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchProducts(name, category, minPrice, maxPrice, pageable)
        );
    }

    // @GetMapping("/{id}") maneja GET /api/v1/products/1
    // @PathVariable extrae el {id} de la URL
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    // @PostMapping maneja peticiones HTTP POST
    // Endpoint: POST /api/v1/products
    // @RequestBody convierte el JSON del body a ProductRequest automáticamente
    // @Valid activa las validaciones del DTO (@NotBlank, @Min, etc.)
    @PostMapping
    // ResponseEntity.status(201) devuelve HTTP 201 Created en lugar de 200
    // 201 es el código correcto cuando se crea un recurso nuevo
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.create(request));
    }

    // @PutMapping maneja peticiones HTTP PUT
    // Endpoint: PUT /api/v1/products/1
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    // @DeleteMapping maneja peticiones HTTP DELETE
    // Endpoint: DELETE /api/v1/products/1
    @DeleteMapping("/{id}")
    // HTTP 204 No Content es el código correcto al eliminar
    // No devuelve body, solo confirma que se eliminó
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}