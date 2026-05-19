package unilibre.edu.co.Picas_Fijas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException() {
        super("Recurso no encontrado");
    }
    public ResourceNotFoundException(String mensaje) {
        super(mensaje);
    }
}
