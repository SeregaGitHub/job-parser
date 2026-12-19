package ru.kraser.job_parser.security;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.service.UserService;

import static ru.kraser.job_parser.util.Constant.*;
import static ru.kraser.job_parser.util.Constant.CREATE_USER_ATTRIBUTE;
import static ru.kraser.job_parser.util.Constant.REGISTER_URL;
import static ru.kraser.job_parser.util.Constant.REGISTER_VIEW;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping(REGISTER_URL)
    public Mono<String> showRegisterForm(Model model) {
        if (!model.containsAttribute(CREATE_USER_ATTRIBUTE)) {
            model.addAttribute(
                    CREATE_USER_ATTRIBUTE,
                    new CreateUserDto(null, null, null, null)
            );
        }
        return Mono.just(REGISTER_VIEW);
    }

    @PostMapping(REGISTER_URL)
    public Mono<String> register(
            @Valid @ModelAttribute(CREATE_USER_ATTRIBUTE) CreateUserDto createUserDto, BindingResult bindingResult
    ) {

        if (bindingResult.hasErrors()) return Mono.just(REGISTER_VIEW);

        return userService.registerUser(createUserDto)
                .thenReturn("redirect:/login?registered=true")
                .onErrorResume(AlreadyExistsException.class, ex -> {
                    bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
                    return Mono.just(REGISTER_VIEW);
                });
    }

    @GetMapping(LOGIN_URL)
    public Mono<String> loginPage() {
        return Mono.just(LOGIN_VIEW);
    }
}