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
import ru.kraser.job_parser.dto.RegisterUserForm;
import ru.kraser.job_parser.service.UserService;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/")
    public Mono<String> index() {
        return Mono.just("index");
    }

    @GetMapping("/register")
    public Mono<String> showRegisterForm(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute(
                    "registerForm",
                    new RegisterUserForm(null, null, null, null)
            );
        }
        return Mono.just("register");
    }

    @PostMapping("/register")
    public Mono<String> register(
            @Valid @ModelAttribute("registerForm") RegisterUserForm registerForm,
            BindingResult bindingResult) {

        if (registerForm.password() != null
                && registerForm.passwordConfirmation() != null
                && !registerForm.password().equals(registerForm.passwordConfirmation())) {
            bindingResult.rejectValue("passwordConfirmation",
                    "passwords.mismatch", "Пароли не совпадают.");
        }

        if (bindingResult.hasErrors()) return Mono.just("register");


        return userService.createUser(registerForm.toCreateUserDto())
                .thenReturn("redirect:/login?registered=true")
                .onErrorResume(DataIntegrityViolationException.class, ex -> {
                    bindingResult.rejectValue("username", "duplicate",
                            "Пользователь с таким username или email уже существует.");
                    return Mono.just("register");
                });
    }

    @GetMapping("/login")
    public Mono<String> loginPage() {
        return Mono.just("login");
    }
}