package ru.kraser.job_parser.initializer;

import com.github.f4b6a3.uuid.UuidCreator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.model.User;
import ru.kraser.job_parser.repository.UserRepository;

@Slf4j
@RequiredArgsConstructor
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    @Value("${default.admin.name}")
    private String defaultAdminName;

    @Value("${default.admin.password}")
    private String defaultAdminPassword;

    @Value("${default.admin.email}")
    private String defaultAdminEmail;

    private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        log.info("Try to find is enabled admin user exist...");
        Boolean isAdminExists = userRepository.existsByRoleAndEnabledTrue(Role.ADMIN)
                .block();

        if (Boolean.FALSE.equals(isAdminExists)) {
            log.info("Enabled admin user not exist.");
            restoreOrCreateAdmin();
        } else {
            log.info("Enabled admin user exist.");
        }

        log.info("========== Start JOB PARSER application ==========");
    }

    private void restoreOrCreateAdmin() {
        userRepository.findUserByUsername(defaultAdminName)
                .flatMap(adminUser -> {
                    log.info("Default admin user exist but is not an enabled ADMIN - restoring admin user...");
                    adminUser.setEnabled(true);
                    adminUser.setRole(Role.ADMIN);
                    return userRepository.save(adminUser)
                            .doOnNext(restoredAdmin ->
                                    log.info("Default admin user - restored.")
                            );
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.info("Default admin user not exist - creating admin user...");
                    User newAdmin = User.builder()
                            .id(UuidCreator.getTimeOrderedEpoch())
                            .username(defaultAdminName)
                            .password(passwordEncoder.encode(defaultAdminPassword))
                            .email(defaultAdminEmail)
                            .role(Role.ADMIN)
                            .enabled(true)
                            .build();
                    return userRepository.save(newAdmin)
                            .doOnNext(savedAdmin -> {
                                savedAdmin.setNewEntity(false);
                                log.info("Default admin user - created.");
                            });
                }))
                .block();
    }
}
