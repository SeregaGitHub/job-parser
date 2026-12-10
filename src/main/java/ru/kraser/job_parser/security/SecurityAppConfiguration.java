package ru.kraser.job_parser.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.model.User;
import ru.kraser.job_parser.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class SecurityAppConfiguration {

    private final UserRepository userRepository;

    @Bean
    public ReactiveUserDetailsService reactiveUserDetailsService() {
        return username -> userRepository.findUserByUsername(username)
                .filter(User::isEnabled)
                .map(UserPrincipal::new)
                .cast(UserDetails.class)
                .switchIfEmpty(Mono.error(
                                new UsernameNotFoundException("Неверное имя пользователя или пароль.")
                        )
                );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
