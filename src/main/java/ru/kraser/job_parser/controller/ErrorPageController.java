package ru.kraser.job_parser.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import reactor.core.publisher.Mono;

import static ru.kraser.job_parser.util.Constant.ERROR_URL;
import static ru.kraser.job_parser.util.Constant.ERROR_VIEW;

@Controller
@RequestMapping(ERROR_URL)
public class ErrorPageController {

    @GetMapping("/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Mono<String> forbidden() {
        return Mono.just(ERROR_VIEW + "/403");
    }

    @GetMapping("/404")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Mono<String> notFound() {
        return Mono.just(ERROR_VIEW + "/404");
    }

    @GetMapping("/500")
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<String> serverError() {
        return Mono.just(ERROR_VIEW + "/500");
    }
}
