package br.com.maranatha.adapter.in.web.exception;

import br.com.maranatha.application.exception.*;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class) // --> 404 Not Found
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class) // --> 409 Conflict
    public ResponseEntity<ApiErrorResponse> handleConflict(ResourceAlreadyExistsException ex) {
        return buildResponse(HttpStatus.CONFLICT, ErrorCode.RESOURCE_ALREADY_EXISTS, ex.getMessage());
    }

    @ExceptionHandler(TokenExpiredException.class) // --> 401 Unauthorized
    public ResponseEntity<ApiErrorResponse> handleTokenExpired(TokenExpiredException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ErrorCode.TOKEN_EXPIRED, ex.getMessage());
    }

    @ExceptionHandler(InvalidTokenException.class) // --> 400 Bad Request
    public ResponseEntity<ApiErrorResponse> handleInvalidToken(InvalidTokenException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.INVALID_TOKEN, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenAccessException.class) // --> 403 Forbidden
    public ResponseEntity<ApiErrorResponse> handleForbiddenAccess(ForbiddenAccessException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ErrorCode.ACCESS_DENIED, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class) // --> 400 Bad Request
    public ResponseEntity<ApiErrorResponse> handleJsonError(HttpMessageNotReadableException ex) {

        String message = "Invalid JSON format or data type.";

        if (ex.getCause() instanceof InvalidFormatException ifx) {
            message = String.format("Invalid value '%s' for type '%s'. Allowed values are usually defined in the documentation.",
                    ifx.getValue(),
                    ifx.getTargetType().getSimpleName());
        }

        logger.warn("JSON Parse Error: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(BusinessRuleException.class) // --> 400 Bad Request
    public ResponseEntity<ApiErrorResponse> handleBusinessRule(BusinessRuleException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.BUSINESS_RULE_VIOLATION, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class) // --> 401 Unauthorized
    public ResponseEntity<ApiErrorResponse> handleAuthError(InvalidCredentialsException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ErrorCode.INVALID_CREDENTIALS, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) // --> 400 Bad Request from @Valid annotation
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<ApiErrorResponse.ValidationError> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new ApiErrorResponse.ValidationError(err.getField(), err.getDefaultMessage()))
                .toList();

        ApiErrorResponse response = new ApiErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ErrorCode.VALIDATION_ERROR,
                "Validation Error",
                LocalDateTime.now(),
                errors
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(FileUploadException.class) // --> 502 Bad Gateway
    public ResponseEntity<ApiErrorResponse> handleFileUpload(FileUploadException ex) {
        logger.error("Failed to upload file to storage", ex);
        return buildResponse(HttpStatus.BAD_GATEWAY, ErrorCode.FILE_UPLOAD_ERROR, ex.getMessage());
    }

    @ExceptionHandler(ExternalServiceException.class) // --> 502 Bad Gateway
    public ResponseEntity<ApiErrorResponse> handleExternalService(ExternalServiceException ex) {
        logger.error("External service error: {}", ex.getMessage());
        return buildResponse(HttpStatus.BAD_GATEWAY, ErrorCode.EXTERNAL_SERVICE_ERROR, ex.getMessage());
    }

    @ExceptionHandler(QRCodeGenerationException.class)
    public ResponseEntity<ApiErrorResponse> handleQRCodeError(QRCodeGenerationException ex) {
        logger.error("Failed to generate QR Code", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.QR_CODE_GENERATION_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidImageException.class)
    public ResponseEntity<ApiErrorResponse> handleImageError(InvalidImageException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidYouTubeUrlException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidYouTubeUrl(InvalidYouTubeUrlException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, ex.getMessage());
    }


    @ExceptionHandler({AccessDeniedException.class, AuthorizationDeniedException.class}) // --> 403 Forbidden
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(Exception ex) {
        logger.warn("Access denied {}", ex.getMessage());
        return buildResponse(HttpStatus.FORBIDDEN, ErrorCode.ACCESS_DENIED,
                "Access denied: You do not have permission to perform this action.");
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingFile(MissingServletRequestPartException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ErrorCode.FILE_UPLOAD_ERROR, ex.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNoResourceFoundException(NoResourceFoundException ex) {
        logger.debug("Not Found Resource: {}", ex.getResourcePath());
        return buildResponse(HttpStatus.NOT_FOUND, ErrorCode.RESOURCE_NOT_FOUND,
                "The resource requested was not found: /" + ex.getResourcePath());
    }

    @ExceptionHandler(ResponseStatusException.class) // ? ? ?
    public ResponseEntity<ApiErrorResponse> handleResponseStatusException(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        String message = ex.getReason();

        if (message == null || message.isBlank()) {
            message = "An error occurred processing the request";
        }

        ErrorCode code = switch (status) {
            case NOT_FOUND -> ErrorCode.RESOURCE_NOT_FOUND;
            case BAD_REQUEST -> ErrorCode.VALIDATION_ERROR;
            case FORBIDDEN, UNAUTHORIZED -> ErrorCode.ACCESS_DENIED;
            case CONFLICT -> ErrorCode.RESOURCE_ALREADY_EXISTS;
            case INTERNAL_SERVER_ERROR -> ErrorCode.INTERNAL_SERVER_ERROR;

            default -> ErrorCode.UNKNOWN_ERROR;
        };

        return buildResponse(status, code, message);
    }

    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleAsyncRequestNotUsableException(AsyncRequestNotUsableException ex) {
        logger.warn("Async connection ended by client (Broken Pipe): {}", ex.getMessage());
    }

    @ExceptionHandler(Exception.class) // --> (Fallback) 500 Internal Server Error
    public ResponseEntity<ApiErrorResponse> handleGeneral(Exception ex) {
        logger.error("Unexpected error", ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_SERVER_ERROR, "Internal Server Error. Please contact support.");
    }

    // Always let this method as last in this class
    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, ErrorCode errorCode, String message) {
        ApiErrorResponse response = new ApiErrorResponse(
                status.value(),
                errorCode,
                message,
                LocalDateTime.now(),
                null // null because generic exceptions don't have a validation list field
        );
        return ResponseEntity.status(status).body(response);
    }
}
