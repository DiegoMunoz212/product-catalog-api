package com.portfolio.catalog.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// @ResponseStatus le dice a Spring que cuando se lance esta excepción
// automáticamente devuelva un HTTP 404 Not Found al cliente
// En lugar de un error 500 genérico
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ProductNotFoundException extends RuntimeException {

    // Constructor que recibe el mensaje de error
    // Ejemplo: "Product not found with id: 5"
    public ProductNotFoundException(String message) {
        // Llama al constructor de RuntimeException con el mensaje
        super(message);
    }
}