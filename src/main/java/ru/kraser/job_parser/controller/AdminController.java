package ru.kraser.job_parser.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Mono;

import static ru.kraser.job_parser.util.Constant.*;

@Controller
@RequestMapping(ADMIN_URL)
@RequiredArgsConstructor
public class AdminController {

    @GetMapping(USER_LIST_URL)
    public Mono<String> usersList() {
        return Mono.just("admin/users");   // шаблон templates/admin/users.html
    }
}
