package com.techlab.excepciones;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

// Atrapa las excepciones que salen de cualquier controller y las convierte
// en una respuesta con el código HTTP correcto y un JSON {codigo, mensaje, fecha}.
@RestControllerAdvice
public class ManejadorGlobalExcepciones {

    // 404: se pidió algo que no existe. Atrapa a todas las subclases
    // (ProductoNoEncontradoException, CategoriaNoEncontradaException, ...).
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorRespuesta> recursoNoEncontrado(RecursoNoEncontradoException e) {
        return responder(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 400: un pedido pide más unidades de las que hay en stock.
    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ErrorRespuesta> stockInsuficiente(StockInsuficienteException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 400: falló alguna validación de @Valid (nombre vacío, precio negativo, etc.).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorRespuesta> datosInvalidos(MethodArgumentNotValidException e) {
        String mensaje = "Los datos enviados no son válidos.";
        if (!e.getBindingResult().getFieldErrors().isEmpty()) {
            FieldError primerError = e.getBindingResult().getFieldErrors().get(0);
            mensaje = primerError.getDefaultMessage();
        }
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 400: el cuerpo no es un JSON válido o trae texto donde va un número.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorRespuesta> jsonInvalido(HttpMessageNotReadableException e) {
        return responder(HttpStatus.BAD_REQUEST,
                "El cuerpo de la petición no es un JSON válido o tiene datos del tipo incorrecto.");
    }

    // 400: un parámetro de la URL no tiene el tipo esperado (por ejemplo /api/productos/abc).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorRespuesta> parametroInvalido(MethodArgumentTypeMismatchException e) {
        String mensaje = "El parámetro '" + e.getName() + "' tiene un valor inválido.";
        if (Integer.class.equals(e.getRequiredType())) {
            mensaje = "El " + e.getName().toUpperCase() + " debe ser un número entero.";
        }
        return responder(HttpStatus.BAD_REQUEST, mensaje);
    }

    // 400: alguna regla de negocio rechazó los datos.
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorRespuesta> argumentoInvalido(IllegalArgumentException e) {
        return responder(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 404: la ruta no existe (por ejemplo /api/productoss).
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorRespuesta> rutaInexistente(NoResourceFoundException e) {
        return responder(HttpStatus.NOT_FOUND, "La ruta /" + e.getResourcePath() + " no existe.");
    }

    // 405: la ruta existe pero no acepta ese método (por ejemplo DELETE /api/productos).
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorRespuesta> metodoNoPermitido(HttpRequestMethodNotSupportedException e) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED,
                "El método " + e.getMethod() + " no está permitido en esta ruta.");
    }

    // 500: cualquier otro error. No se muestra el detalle interno al cliente.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespuesta> errorInesperado(Exception e) {
        return responder(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error inesperado. Intentá de nuevo más tarde.");
    }

    private ResponseEntity<ErrorRespuesta> responder(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(new ErrorRespuesta(estado.value(), mensaje));
    }
}
