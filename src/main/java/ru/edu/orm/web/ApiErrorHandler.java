package ru.edu.orm.web;
import ru.edu.orm.service.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice
public class ApiErrorHandler {
    public record ErrorBody(Instant timestamp, int status, String message, String path, Map<String,String> fields) {}
    private ResponseEntity<ErrorBody> error(HttpStatus status, String message, HttpServletRequest request, Map<String,String> fields) {
        return ResponseEntity.status(status).body(new ErrorBody(Instant.now(),status.value(),message,request.getRequestURI(),fields));
    }
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorBody> domain(ApiException e, HttpServletRequest request) { return error(e.getStatus(),e.getMessage(),request,Map.of()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> validation(MethodArgumentNotValidException e, HttpServletRequest request) {
        Map<String,String> fields = new LinkedHashMap<>(); e.getBindingResult().getFieldErrors().forEach(f -> fields.putIfAbsent(f.getField(),f.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST,"Validation failed",request,fields);
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorBody> badRequest(Exception e, HttpServletRequest request) { return error(HttpStatus.BAD_REQUEST,"Malformed request or invalid parameter",request,Map.of()); }
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ErrorBody> conflict(Exception e, HttpServletRequest request) { return error(HttpStatus.CONFLICT,"Duplicate value, dependent records or concurrent update",request,Map.of()); }
}
