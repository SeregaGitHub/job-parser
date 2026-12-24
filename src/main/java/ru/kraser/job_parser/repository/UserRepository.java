package ru.kraser.job_parser.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.model.User;

import java.util.UUID;

public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    Mono<Boolean> existsByRoleAndEnabledTrue(Role role);

    Mono<User> findUserByUsername(String username);

    Mono<Long> countByEnabledTrue();

    Flux<User> findAllByEnabledTrue(Pageable pageable);
}
