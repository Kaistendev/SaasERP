package dev.kaisten.SaasErp.exception;

import dev.kaisten.SaasErp.dto.common.ApiErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the SaasERP REST API.
 *
 * <p>Intercepts exceptions thrown from any {@code @Controller} and converts them
 * into a standardised {@link dev.kaisten.SaasErp.dto.common.ApiErrorResponse} JSON body.
 * This centralises error formatting and prevents raw stack traces from leaking to clients.
 *
 * <p>HTTP status mapping:
 * <ul>
 *   <li>{@link ResourceNotFoundException}        → {@code 404 Not Found}</li>
 *   <li>{@link org.springframework.web.bind.MethodArgumentNotValidException} → {@code 400 Bad Request}</li>
 *   <li>{@link org.springframework.dao.DataIntegrityViolationException}       → {@code 409 Conflict}</li>
 *   <li>{@link EmailAlreadyExistsException}       → {@code 409 Conflict}</li>
 *   <li>{@link TokenRefreshException}             → {@code 403 Forbidden}</li>
 *   <li>{@link org.springframework.security.authentication.BadCredentialsException} → {@code 401 Unauthorized}</li>
 *   <li>{@link org.springframework.security.access.AccessDeniedException}     → {@code 403 Forbidden}</li>
 *   <li>Any other {@link Exception}               → {@code 500 Internal Server Error}</li>
 * </ul>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** Handles {@link ResourceNotFoundException} → HTTP 404. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException ex, WebRequest request) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND, request, null);
    }

    /** Handles Bean Validation failures ({@code @Valid}). Returns a map of field → error message → HTTP 400. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return buildErrorResponse("Validation failed", HttpStatus.BAD_REQUEST, request, errors);
    }

    /** Handles database constraint violations (e.g. unique key) → HTTP 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex, WebRequest request) {
        return buildErrorResponse("Data integrity violation", HttpStatus.CONFLICT, request, null);
    }

    /** Catch-all fallback for unhandled exceptions → HTTP 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGlobalException(Exception ex, WebRequest request) {
        return buildErrorResponse("An internal error occurred: " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request, null);
    }

    /** Handles duplicate email registration attempts → HTTP 409. */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex, WebRequest request) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.CONFLICT, request, null);
    }

    /** Handles expired or invalid refresh tokens → HTTP 403. */
    @ExceptionHandler(TokenRefreshException.class)
    public ResponseEntity<ApiErrorResponse> handleTokenRefreshException(TokenRefreshException ex, WebRequest request) {
        return buildErrorResponse(ex.getMessage(), HttpStatus.FORBIDDEN, request, null);
    }

    /** Handles wrong email/password during login → HTTP 401. */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentialsException(BadCredentialsException ex, WebRequest request) {
        return buildErrorResponse("Invalid email or password", HttpStatus.UNAUTHORIZED, request, null);
    }

    /** Handles endpoint access by users without the required role → HTTP 403. */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        return buildErrorResponse("Access denied", HttpStatus.FORBIDDEN, request, null);
    }

    /**
     * Builds a standardised {@link ApiErrorResponse} and wraps it in a {@link ResponseEntity}.
     *
     * @param message a human-readable error summary.
     * @param status  the HTTP status code to return.
     * @param request the current web request (used to extract the path).
     * @param errors  optional map of field-level validation errors; {@code null} for non-validation errors.
     * @return a fully built error response entity.
     */
    private ResponseEntity<ApiErrorResponse> buildErrorResponse(String message, HttpStatus status, WebRequest request, Map<String, String> errors) {
        ApiErrorResponse response = ApiErrorResponse.builder()
                .message(message)
                .status(status.value())
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false))
                .errors(errors)
                .build();
        return new ResponseEntity<>(response, status);
    }
}
