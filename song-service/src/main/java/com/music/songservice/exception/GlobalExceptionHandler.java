package com.music.songservice.exception;

import com.music.songservice.dto.ValidationErrorResponse;
import com.music.songservice.dto.ErrorResponse;
import jakarta.persistence.ElementCollection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException exception){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(SongNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSongNotFound(SongNotFoundException exception){
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(SongAlreadyExistException.class)
    public ResponseEntity<ErrorResponse> handleSongAlreadyExist(SongAlreadyExistException exception){
        return buildErrorResponse(HttpStatus.CONFLICT, exception.getMessage());
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid Content-Type: %s. Only application/json is supported"
                .formatted(exception.getContentType()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException exception){

        Map<String, String> details = new TreeMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> details.putIfAbsent(
                        error.getField(),
                        Objects.requireNonNullElse(error.getDefaultMessage(), "Invalid value")
                ));
        ValidationErrorResponse response = new ValidationErrorResponse(
                "Validation field",
                "400",
                details);

        return ResponseEntity.badRequest()
                .body(new ValidationErrorResponse(
                        "Validation error",
                        "400",
                        details
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidBody(HttpMessageNotReadableException exception){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Request body is missing or invalid");
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException exception){

        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Missing required parameter: "
        + exception.getParameterName());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException exception){
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid value for parameter: "
        + exception.getName());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception exception){

        if (exception instanceof org.springframework.web.ErrorResponse errorResponse){
            HttpStatusCode status = errorResponse.getStatusCode();

            if (status.is4xxClientError()){
                HttpStatus knownStatus = HttpStatus.resolve(status.value());

                String message = knownStatus != null
                        ? knownStatus.getReasonPhrase()
                        : "Invalid request";

                return ResponseEntity.status(status)
                        .headers(errorResponse.getHeaders())
                        .body(new ErrorResponse(
                                message,
                                String.valueOf(status.value())
                                ));

            }
        }

        log.error("Unexpected error occurred", exception);

        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred"
        );
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String message){
        ErrorResponse response = new ErrorResponse(message, String.valueOf(status.value()));

        return ResponseEntity.status(status).body(response);
    }
}
