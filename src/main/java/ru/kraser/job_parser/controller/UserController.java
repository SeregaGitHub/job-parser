package ru.kraser.job_parser.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.service.UserService;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/register")
    public Mono<String> showRegisterForm(Model model) {
        if (!model.containsAttribute("createUserDto")) {
            model.addAttribute(
                    "createUserDto",
                    new CreateUserDto(null, null, null, null)
            );
        }
        return Mono.just("register");
    }

    @PostMapping("/register")
    public Mono<String> register(
            @Valid @ModelAttribute("createUserDto") CreateUserDto createUserDto, BindingResult bindingResult
    ) {

        if (bindingResult.hasErrors()) return Mono.just("register");

        return userService.createUser(createUserDto)
                .thenReturn("redirect:/login?registered=true")
                .onErrorResume(AlreadyExistsException.class, ex -> {
                    bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
                    return Mono.just("register");
                });
    }
}