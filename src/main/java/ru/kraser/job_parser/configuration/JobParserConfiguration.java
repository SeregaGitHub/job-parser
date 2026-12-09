package ru.kraser.job_parser.configuration;

// import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;

@Configuration
@EnableR2dbcAuditing
public class JobParserConfiguration {

    /*@Bean                                        // Если есть поля @CreatedBy и @LastModifiedBy
    public ReactiveAuditorAware<UUID> auditorAware() {
        return () -> ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(User.class::isInstance)    // ваш UserDetails
                .map(User.class::cast)
                .map(User::getId)
                .switchIfEmpty(Mono.empty());      // NULL вместо "system"
    }*/
}
