package org.example.insuranceapp.error;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class CustomExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<List<ErrorModel>> handleBusinessException(BusinessException ex) {
        HttpStatus status = ex.getErrors().stream()
                .map(err -> {
                    try {
                        return ErrorCode.valueOf(err.getCode()).getStatus();
                    } catch (IllegalArgumentException ignore) {
                        return HttpStatus.BAD_REQUEST;
                    }
                })
                .findFirst()
                .orElse(HttpStatus.BAD_REQUEST);

        log.warn("BusinessException -> status={}, errors={}", status, ex.getErrors());
        return new ResponseEntity<>(ex.getErrors(), status);
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<List<ErrorModel>> handleValidationException(MethodArgumentNotValidException ex) {
        List<ErrorModel> errors = new ArrayList<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.add(new ErrorModel(fe.getField(), fe.getDefaultMessage()));
        }
        log.warn("Validation failed -> errors={}", errors);
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<List<ErrorModel>> handleJsonParseError(HttpMessageNotReadableException ex) {
        List<ErrorModel> errors = new ArrayList<>();

        // ENUM invalid
        if (ex.getCause() instanceof InvalidFormatException ife) {
            Class<?> targetType = ife.getTargetType();
            if (targetType != null && targetType.isEnum()) {
                errors.add(new ErrorModel(
                        "InvalidEnumValue",
                        "Value must be one of: " + Arrays.toString(targetType.getEnumConstants())
                ));
                log.warn("Invalid enum value -> {}", ife.getValue());
                return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
            }
        }

        errors.add(new ErrorModel("InvalidRequestBody", "Malformed JSON"));
        log.warn("Malformed JSON request body", ex);
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<List<ErrorModel>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {

        String paramName = ex.getName();
        Class<?> requiredType = ex.getRequiredType();

        // ENUM invalid in query params / path variables
        if (requiredType != null && requiredType.isEnum()) {
            String allowed = Arrays.toString(requiredType.getEnumConstants());
            return new ResponseEntity<>(
                    List.of(new ErrorModel(
                            "InvalidEnumValue",
                            "Invalid value for '" + paramName + "'. Allowed values: " + allowed
                    )),
                    HttpStatus.BAD_REQUEST
            );
        }

        return new ResponseEntity<>(
                List.of(new ErrorModel(paramName, "Invalid value")),
                HttpStatus.BAD_REQUEST
        );
    }


}
