package ru.kraser.job_parser.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.service.UserService;

import java.net.URI;
import java.util.UUID;

import static ru.kraser.job_parser.util.Constant.*;

@Configuration
@RequiredArgsConstructor
@EnableWebFluxSecurity
public class SecurityWebConfiguration {

    private final UserService userService;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(
                                ROOT_URL, REGISTER_URL, LOGIN_URL,
                                ERROR_URL + "/**",
                                "/css/**", "/js/**"
                        ).permitAll()
                        .pathMatchers(ADMIN_URL + "/**").hasRole(Role.ADMIN.name())
                        .pathMatchers(USER_URL + "/**").hasAnyRole(Role.ADMIN.name(), Role.USER.name())
                        .anyExchange().authenticated()
                )
                .formLogin(form -> form
                        .loginPage(LOGIN_URL)
                        .authenticationSuccessHandler(authenticationSuccessHandler())
                )
                .logout(
                        logout -> logout
                                .logoutUrl(LOGOUT_URL)
                                .logoutSuccessHandler(logoutSuccessHandler())
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler(accessDeniedHandler())
                )
                .build();
    }

    @Bean
    public ServerAuthenticationSuccessHandler authenticationSuccessHandler() {
        return (webFilterExchange, authentication) -> {
            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
            UUID userId = principal.getUser().getId();

            return userService.updateLastLoginAt(userId)
                    .then(Mono.defer(() -> {
                        String target = authentication.getAuthorities().stream()
                                .anyMatch(a -> a.getAuthority()
                                        .equals(ROLE_PREFIX + Role.ADMIN.name()))
                                ? ADMIN_URL + USER_LIST_URL
                                : USER_URL + SUBSCRIPTIONS_URL;

                        ServerWebExchange exchange = webFilterExchange.getExchange();
                        exchange.getResponse().getHeaders().setLocation(URI.create(target));
                        exchange.getResponse().setStatusCode(HttpStatus.FOUND);
                        return exchange.getResponse().setComplete();
                    }));
        };
    }

    @Bean
    public ServerLogoutSuccessHandler logoutSuccessHandler() {
        RedirectServerLogoutSuccessHandler handler = new RedirectServerLogoutSuccessHandler();
        handler.setLogoutSuccessUrl(URI.create(ROOT_URL));
        return handler;
    }

    @Bean
    public ServerAccessDeniedHandler accessDeniedHandler() {
        return (exchange, denied) -> {
            exchange.getResponse().setStatusCode(HttpStatus.FOUND);
            exchange.getResponse().getHeaders().setLocation(URI.create(ERROR_URL + "/403"));
            return exchange.getResponse().setComplete();
        };
    }
}
