package ru.kraser.job_parser.configuration;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import reactor.core.publisher.Mono;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public Mono<Void> addCommonAttributes(Model model) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(auth -> {
                    boolean authenticated = auth.isAuthenticated()
                            && !(auth instanceof AnonymousAuthenticationToken);
                    model.addAttribute("isAuthenticated", authenticated);
                    model.addAttribute("username", authenticated ? auth.getName() : null);
                    return auth;
                })
                .switchIfEmpty(Mono.defer(() -> {
                    model.addAttribute("isAuthenticated", false);
                    model.addAttribute("username", null);
                    return Mono.empty();
                }))
                .then();
    }
}