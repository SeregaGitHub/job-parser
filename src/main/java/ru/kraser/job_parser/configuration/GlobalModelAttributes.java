package ru.kraser.job_parser.configuration;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute
    public Mono<Void> addCommonAttributes(Model model, ServerWebExchange exchange) {
        Mono<Void> csrf = csrfToken(exchange)
                .doOnNext(token -> model.addAttribute("_csrf", token))
                .then();

        Mono<Void> auth = ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(a -> {
                    boolean authenticated = a.isAuthenticated()
                            && !(a instanceof AnonymousAuthenticationToken);
                    model.addAttribute("isAuthenticated", authenticated);
                    model.addAttribute("username", authenticated ? a.getName() : null);
                    return a;
                })
                .switchIfEmpty(Mono.defer(() -> {
                    model.addAttribute("isAuthenticated", false);
                    model.addAttribute("username", null);
                    return Mono.empty();
                }))
                .then();

        return csrf.then(auth);
    }

    private Mono<CsrfToken> csrfToken(ServerWebExchange exchange) {
        Mono<CsrfToken> token = exchange.getAttribute(CsrfToken.class.getName());
        return token != null ? token : Mono.empty();
    }
}