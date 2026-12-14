package ru.kraser.job_parser.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.exception.NotFoundException;

import static ru.kraser.job_parser.util.Constant.ERROR_VIEW;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Mono<String> handleNotFound(NotFoundException ex) {
        log.warn("NotFoundException: {}", ex.getMessage());
        return Mono.just(ERROR_VIEW + "/404");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Mono<String> handleAccessDenied(AccessDeniedException ex) {
        log.warn("AccessDeniedException: {}", ex.getMessage());
        return Mono.just(ERROR_VIEW + "/403");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public Mono<String> handleResponseStatus(ResponseStatusException ex) {
        int statusCode = ex.getStatusCode().value();
        log.warn("ResponseStatusException: {} - {}", statusCode, ex.getReason());
        return Mono.just(
                switch (statusCode) {
                    case 403 -> ERROR_VIEW + "/403";
                    case 404 -> ERROR_VIEW + "/404";
                    default -> ERROR_VIEW + "/500";
                }
        );
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<String> handleException(Exception ex) {
        log.error("Server error.", ex);
        return Mono.just(ERROR_VIEW + "/500");
    }
}
