package io.github.kosmaliczi.songover.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String CODE_PROPERTY = "code";
    private static final String EXCEPTION_SUFFIX = "Exception";

    @ExceptionHandler(BaseBusinessException.class)
    public ProblemDetail handleBusinessException(BaseBusinessException ex) {
        log.warn("Business exception occurred: {}", ex.getMessage());
        return problem(ex.getHttpStatus(), codeOf(ex), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

        log.warn("Validation failed: {}", errors);

        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "validationFailed", "Validation failed");
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation occurred: {}", ex.getMessage());
        return problem(HttpStatus.CONFLICT, "dataConflict", "Operation conflicts with existing data");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(OptimisticLockingFailureException ex) {
        log.warn("Optimistic locking violation occurred: {}", ex.getMessage());
        return problem(HttpStatus.CONFLICT, "concurrentModification", "Resource was modified by another request");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Http message not readable occurred: {}", ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "malformedRequest", "Malformed JSON request");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Wrong parameter type: {}", ex.getMessage());
        return problem(HttpStatus.BAD_REQUEST, "invalidParameter", "Wrong value for parameter: " + ex.getName());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getMessage());
        return problem(HttpStatus.UNAUTHORIZED, "unauthorized", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        log.warn("Access denied: {}", ex.getMessage());
        return problem(HttpStatus.FORBIDDEN, "forbidden", "Access denied");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        if (ex instanceof ErrorResponse errorResponse) {
            log.warn("Request error: {}", ex.getMessage());
            ProblemDetail problem = errorResponse.getBody();
            problem.setProperty(CODE_PROPERTY, codeOf(errorResponse.getStatusCode()));
            return problem;
        }
        log.error("Unexpected error occurred", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "unexpectedError", "Unexpected error occurred");
    }

    public static ProblemDetail problem(HttpStatusCode status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty(CODE_PROPERTY, code);
        return problem;
    }

    private static String codeOf(BaseBusinessException ex) {
        String name = ex.getClass().getSimpleName();
        if (name.endsWith(EXCEPTION_SUFFIX)) {
            name = name.substring(0, name.length() - EXCEPTION_SUFFIX.length());
        }
        return Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    private static String codeOf(HttpStatusCode statusCode) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        if (status == null) {
            return "requestFailed";
        }
        String[] words = status.name().toLowerCase(Locale.ROOT).split("_");
        StringBuilder code = new StringBuilder(words[0]);
        for (int i = 1; i < words.length; i++) {
            code.append(Character.toUpperCase(words[i].charAt(0))).append(words[i].substring(1));
        }
        return code.toString();
    }
}
