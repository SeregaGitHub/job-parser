package ru.kraser.job_parser.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebSession;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.ChangeUserPasswordDto;
import ru.kraser.job_parser.dto.UpdateUserDto;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.service.UserService;

import static ru.kraser.job_parser.util.Constant.*;

@Controller
@RequestMapping(USER_URL)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping(SUBSCRIPTIONS_URL)
    public Mono<String> subscriptions() {
        return Mono.just("user/subscriptions");
    }

    @GetMapping(PROFILE_EDIT_URL)
    public Mono<String> showProfileEditForm(Model model) {
        return userService.getCurrentUser()
                .doOnNext(user -> {
                    if (!model.containsAttribute(UPDATE_USER_ATTRIBUTE)) {
                        model.addAttribute(UPDATE_USER_ATTRIBUTE,
                                new UpdateUserDto(user.username(), user.email()));
                    }
                })
                .thenReturn(PROFILE_EDIT_VIEW);
    }

    @PostMapping(PROFILE_EDIT_URL)
    public Mono<String> updateUser(
            @Valid @ModelAttribute(UPDATE_USER_ATTRIBUTE) UpdateUserDto dto,
            BindingResult bindingResult,
            ServerWebExchange exchange) {

        if (bindingResult.hasErrors()) return Mono.just(PROFILE_EDIT_VIEW);

        return userService.updateUser(dto)
                .flatMap(userDto -> exchange.getSession()
                        .flatMap(WebSession::invalidate)
                        .thenReturn("redirect:/?profileUpdated=true"))
                .onErrorResume(AlreadyExistsException.class, ex -> {
                    bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
                    return Mono.just(PROFILE_EDIT_VIEW);
                });
    }

    @GetMapping(CHANGE_PASSWORD_URL)
    public Mono<String> showChangePasswordForm(Model model) {
        if (!model.containsAttribute(CHANGE_USER_PASSWORD_ATTRIBUTE)) {
            model.addAttribute(CHANGE_USER_PASSWORD_ATTRIBUTE,
                    new ChangeUserPasswordDto(null, null));
        }
        return Mono.just(CHANGE_PASSWORD_VIEW);
    }

    @PostMapping(CHANGE_PASSWORD_URL)
    public Mono<String> changeUserPassword(
            @Valid @ModelAttribute(CHANGE_USER_PASSWORD_ATTRIBUTE) ChangeUserPasswordDto dto,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) return Mono.just(CHANGE_PASSWORD_VIEW);

        return userService.changeUserPassword(dto)
                .flatMap(userDto -> {
                    String target = userDto.role() == Role.ADMIN
                            ? ADMIN_URL + USER_LIST_URL
                            : USER_URL + SUBSCRIPTIONS_URL;
                    return Mono.just("redirect:" + target + "?passwordChanged=true");
                });
    }
}