package com.n4marco.aoraexambackend.common.exception;

import com.n4marco.aoraexambackend.common.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(
            BadRequestException exception, HttpServletRequest request
    ) {
        return error(HttpStatus.BAD_REQUEST, exception.getCode(), exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(
            ResourceNotFoundException exception, HttpServletRequest request
    ) {
        return error(HttpStatus.NOT_FOUND, exception.getCode(), exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (var fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(),
                    Objects.requireNonNullElse(fieldError.getDefaultMessage(), "Giá trị không hợp lệ"));
        }
        return validationError(request, errors);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleParameterValidation(
            HandlerMethodValidationException exception, HttpServletRequest request
    ) {
        if (exception.isForReturnValue()) {
            throw exception;
        }

        Map<String, String> errors = new LinkedHashMap<>();
        for (var result : exception.getParameterValidationResults()) {
            if (result instanceof ParameterErrors parameterErrors) {
                for (var fieldError : parameterErrors.getFieldErrors()) {
                    errors.putIfAbsent(fieldError.getField(),
                            Objects.requireNonNullElse(fieldError.getDefaultMessage(), "Giá trị không hợp lệ"));
                }
                continue;
            }

            String name = result.getMethodParameter().getParameterName();
            for (var validationError : result.getResolvableErrors()) {
                errors.putIfAbsent(name,
                        Objects.requireNonNullElse(validationError.getDefaultMessage(), "Giá trị không hợp lệ"));
            }
        }
        return validationError(request, errors);
    }

    private ApiErrorResponse validationError(HttpServletRequest request, Map<String, String> errors) {
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Dữ liệu đầu vào không hợp lệ", request, errors);
    }

    private ApiErrorResponse error(
            HttpStatus status, String errorCode, String message, HttpServletRequest request, Map<String, String> errors
    ) {
        return new ApiErrorResponse(
                Instant.now(), status.value(), errorCode, message, request.getRequestURI(), errors);
    }
}
