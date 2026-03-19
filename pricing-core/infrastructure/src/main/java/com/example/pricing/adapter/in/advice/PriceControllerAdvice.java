package com.example.pricing.adapter.in.advice;

import com.example.pricing.dto.ErrorMessageDto;
import com.example.pricing.exception.PriceNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@ControllerAdvice
public class PriceControllerAdvice {

    @ExceptionHandler(PriceNotFoundException.class)
    public ResponseEntity<ErrorMessageDto> handleProductNotFound(PriceNotFoundException ex) {
        log.warn("Price not found: {}", ex.getMessage());
        ErrorMessageDto errorMessage = new ErrorMessageDto("Price not found", ex.getMessage());
        errorMessage.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorMessage);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorMessageDto> handleValidationException(ConstraintViolationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        List<String> details = ex.getConstraintViolations()
                .stream()
                .map(v -> getParameterName(v.getPropertyPath()) + ": " + v.getMessage())
                .toList();

        ErrorMessageDto errorMessage = new ErrorMessageDto("Validation error", "Invalid request parameters")
                .details(details);
        errorMessage.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMessage);
    }

    private String getParameterName(Path path) {
        for (Path.Node node : path) {
            if (node.getKind() == ElementKind.PARAMETER) {
                return node.getName();
            }
        }
        return "unknown";
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorMessageDto> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Parameter type mismatch: {}", ex.getMessage());
        ErrorMessageDto errorMessage =
                new ErrorMessageDto(
                        "Validation error",
                        "Invalid value for parameter '%s'".formatted(ex.getName())
                );
        errorMessage.addDetailsItem(
                "Parameter '%s' must have a valid format".formatted(ex.getName())
        );
        errorMessage.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.badRequest().body(errorMessage);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorMessageDto> handleMissingServletRequestParameter(
            MissingServletRequestParameterException ex) {
        log.warn("Missing request parameter: {}", ex.getMessage());
        ErrorMessageDto errorMessage = new ErrorMessageDto(
                "Validation error",
                "Missing required request parameter"
        );
        errorMessage.addDetailsItem(
                "Parameter '%s' is required".formatted(ex.getParameterName())
        );
        errorMessage.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.badRequest().body(errorMessage);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessageDto> handleGenericException(Exception ex) {
        log.error("Internal server error: {}", ex.getMessage(), ex);
        ErrorMessageDto errorMessage = new ErrorMessageDto("Internal Server Error", "An unexpected error occurred. Please try again later.");
        errorMessage.setTimestamp(OffsetDateTime.now());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorMessage);
    }
}
