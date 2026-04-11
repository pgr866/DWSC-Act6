package dwsc.user.config.client.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ControllerExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<CustomResponse> handleUserNotFound(UserNotFoundException ex) {
        CustomResponse resp = new CustomResponse(ex.getReason());
        return new ResponseEntity<>(resp, ex.getStatusCode());
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<CustomResponse> handleConflict(UserAlreadyExistsException ex) {
        CustomResponse resp = new CustomResponse(ex.getReason());
        return new ResponseEntity<>(resp, ex.getStatusCode());
    }
}
