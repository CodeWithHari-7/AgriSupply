
package AgriSupply.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException exception) {

        String message = exception.getMessage();

        HttpStatus status = HttpStatus.BAD_REQUEST;

        if (message != null && message.contains("already exists")) {
            status = HttpStatus.CONFLICT;
        } else if (message != null && message.contains("not found")) {
            status = HttpStatus.NOT_FOUND;
        }

        Map<String, Object> response = new HashMap<>();

        response.put("success", false);
        response.put("message",
                message == null ? "Request failed" : message);
        response.put("data", null);
        response.put("errors", null);

        return ResponseEntity.status(status).body(response);
    }
}
