package DAOS_TP.error;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolationException;

import DAOS_TP.excepciones.Excepcion;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Excepcion.class)
    public ResponseEntity<ErrorAtributo> manejarExcepcion(Excepcion e) {

        return ResponseEntity.status(e.getStatusCode())
                .body(new ErrorAtributo(e.getAtributo(), e.getMensaje()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorAtributo> manejarConstraintViolation(ConstraintViolationException e) {

        var violacion = e.getConstraintViolations().stream().findFirst();
        String atributo = violacion.map(v -> v.getPropertyPath().toString()).orElse("parametro");
        String mensaje = violacion.map(v -> v.getMessage()).orElse(e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorAtributo(atributo, mensaje));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorAtributo> manejarTipoInvalido(MethodArgumentTypeMismatchException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorAtributo(
                        e.getName(),
                        "El valor ingresado para '" + e.getName() + "' tiene un formato inválido."
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorAtributo> manejarJsonInvalido(HttpMessageNotReadableException e) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorAtributo(
                        "requestBody",
                        "El cuerpo de la petición contiene datos o formatos inválidos."
                ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorAtributo> manejarIntegridadDatos(DataIntegrityViolationException e) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorAtributo(
                        "integridad",
                        "La operación viola una restricción de unicidad o integridad en la base de datos."
                ));
    }
}