package ru.kraser.job_parser.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

import static ru.kraser.job_parser.util.Constant.SUBSCRIPTIONS_URL;
import static ru.kraser.job_parser.util.Constant.USER_URL;

@Controller
@RequestMapping(USER_URL)
@RequiredArgsConstructor
public class UserController {

    @GetMapping(SUBSCRIPTIONS_URL)
    public Mono<String> subscriptions() {
        return Mono.just("user/subscriptions");  // шаблон templates/user/subscriptions.html
    }
}