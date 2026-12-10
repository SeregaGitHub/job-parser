package ru.kraser.job_parser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import reactor.core.publisher.Mono;

import static ru.kraser.job_parser.util.Constant.INDEX_VIEW;
import static ru.kraser.job_parser.util.Constant.ROOT_URL;

@Controller
public class MainController {

    @GetMapping(ROOT_URL)
    public Mono<String> index() {
        return Mono.just(INDEX_VIEW);
    }
}
