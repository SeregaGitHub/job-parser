package ru.kraser.job_parser.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.model.User;

import java.util.UUID;

public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    Mono<Boolean> existsByRoleAndEnabledTrue(Role role);

    Mono<User> findUserByUsername(String username);

    /*
        in UserService:

    return userRepository.save(user)
        .doOnNext(u -> u.setNewEntity(false));
     */

    /*
    public Mono<UserDto> createUser(Mono<CreateUserDto> createUserDtoMono) {
        return createUserDtoMono
            .mapNotNull(userMapper::createUserDtoToUser)
            .doOnNext(user -> user.setPassword(passwordEncoder.encode(user.getPassword())))
            .flatMap(userRepository::save)
            .doOnNext(saved -> saved.setNewEntity(false))   // ← сброс флага после INSERT
            .mapNotNull(userMapper::userToUserDto);
    }
     */
}
