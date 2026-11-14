package DAOS_TP.error;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import DAOS_TP.excepciones.Excepcion;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Excepcion.class)
    public ResponseEntity<ErrorAtributo> manejarExcepcion(Excepcion e) {

        return ResponseEntity.status(e.getStatusCode())
                .body(new ErrorAtributo(e.getAtributo(), e.getMensaje()));
    }
}