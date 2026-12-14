package ru.kraser.job_parser.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.service.UserService;

import static ru.kraser.job_parser.util.Constant.*;

@Controller
@RequestMapping(ADMIN_URL)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping(USER_LIST_URL)
    public Mono<String> usersList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            Model model) {

        return userService.getAllUsers(page, limit, sortBy, direction)
                .doOnNext(pageData -> {
                    model.addAttribute("users", pageData.getContent());
                    model.addAttribute("currentPage", pageData.getNumber());
                    model.addAttribute("totalPages", pageData.getTotalPages());
                    model.addAttribute("totalElements", pageData.getTotalElements());
                    model.addAttribute("size", pageData.getSize());
                    model.addAttribute("numberOfElements", pageData.getNumberOfElements());
                    model.addAttribute("isFirst", pageData.isFirst());
                    model.addAttribute("isLast", pageData.isLast());
                    model.addAttribute("sortBy", sortBy);
                    model.addAttribute("direction", direction);
                })
                .thenReturn("admin/users");
    }
}
