package ru.kraser.job_parser.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.exception.NotFoundException;
import ru.kraser.job_parser.service.UserService;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static ru.kraser.job_parser.util.Constant.ADMIN_URL;
import static ru.kraser.job_parser.util.Constant.USER_LIST_URL;

@Slf4j
@Controller
@RequestMapping(ADMIN_URL)
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping(USER_LIST_URL + "/create")
    public Mono<String> showCreateUserForm(Model model) {
        if (!model.containsAttribute("createUserDto")) {
            model.addAttribute(
                    "createUserDto", new CreateUserDto(
                            null, null, null, null
                    )
            );
        }
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", Role.USER);
        return Mono.just("admin/users/create");
    }

    @PostMapping(USER_LIST_URL + "/create")
    public Mono<String> createUser(
            @Valid @ModelAttribute("createUserDto") CreateUserDto createUserDto,
            BindingResult bindingResult,
            ServerWebExchange exchange,
            Model model) {

        return exchange.getFormData()
                .flatMap(formData -> {
                    String roleStr = formData.getFirst("role");
                    Role role = roleStr != null ? Role.valueOf(roleStr) : Role.USER;

                    if (bindingResult.hasErrors()) {
                        model.addAttribute("roles", Role.values());
                        model.addAttribute("selectedRole", role);
                        return Mono.just("admin/users/create");
                    }

                    return userService.createUserByAdmin(createUserDto, role)
                            .thenReturn("redirect:" + ADMIN_URL + USER_LIST_URL + "?created=true")
                            .onErrorResume(AlreadyExistsException.class, ex -> {
                                bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
                                model.addAttribute("roles", Role.values());
                                model.addAttribute("selectedRole", role);
                                return Mono.just("admin/users/create");
                            });
                });
    }

    @GetMapping(USER_LIST_URL)
    public Mono<String> usersList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            @RequestParam(required = false) String flash,
            Model model) {

        if (flash != null) {
            model.addAttribute("flashMessage", flash);
        }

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

    @PostMapping(USER_LIST_URL + "/{id}/disable")
    public Mono<String> disableUser(@PathVariable UUID id) {
        return userService.disableUser(id)
                .thenReturn("Пользователь успешно удален.")
                .onErrorResume(NotFoundException.class, ex -> Mono.just(ex.getMessage()))
                .onErrorResume(AccessDeniedException.class, ex -> Mono.just(ex.getMessage()))
                .map(message -> "redirect:" + ADMIN_URL + USER_LIST_URL
                        + "?flash=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }
}
