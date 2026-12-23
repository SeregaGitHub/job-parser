package ru.kraser.job_parser.service.service_impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import ru.kraser.job_parser.dto.*;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.exception.NotFoundException;
import ru.kraser.job_parser.mapper.UserMapper;
import ru.kraser.job_parser.repository.UserRepository;
import ru.kraser.job_parser.security.CurrentUserProvider;
import ru.kraser.job_parser.service.UserService;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DatabaseClient databaseClient;
    private final CurrentUserProvider currentUserProvider;

    private static final Set<String> ALLOWED_SORT_VALUES =
            Set.of("username", "email", "role", "createdAt", "updatedAt", "lastLoginAt");
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 50;
    private static final String DEFAULT_SORT_VALUE = "createdAt";

    @Override
    public Mono<UserDto> registerUser(CreateUserDto createUserDto) {
        return createUser(createUserDto, Role.USER)
                .doOnNext(userDto ->
                        log.info("User - '{}', created with id={}", userDto.username(), userDto.id())
                );
    }

    @Override
    public Mono<UserDto> createUserByAdmin(CreateUserDto dto, Role role) {
        return currentUserProvider.getCurrentUser()
                .filter(userPrincipal -> userPrincipal.getUser().getRole() == Role.ADMIN)
                .switchIfEmpty(
                        Mono.error(new AccessDeniedException("Текущий пользователь не является администратором."))
                )
                .flatMap(currentUser -> createUser(dto, role)
                        .doOnNext(userDto ->
                                log.info(
                                        "User - '{}' with role - {}, created with id={} by admin - {} with id={}.",
                                        userDto.username(), userDto.role(), userDto.id(),
                                        currentUser.getUser().getUsername(), currentUser.getUser().getId()
                                )
                        )
                );
    }

    private Mono<UserDto> createUser(CreateUserDto dto, Role role) {
        return Mono.just(dto)
                .mapNotNull(UserMapper::toUser)
                .flatMap(user -> Mono.fromCallable(
                                () -> passwordEncoder.encode(user.getPassword())
                        )
                        .subscribeOn(Schedulers.boundedElastic())
                        .doOnNext(user::setPassword)
                        .thenReturn(user))
                .doOnNext(user -> user.setRole(role))
                .flatMap(userRepository::save)
                .doOnNext(savedUser -> savedUser.setNewEntity(false))
                .doOnError(DataIntegrityViolationException.class, ex -> {
                    log.warn("User - '{}', was not created: {}.",
                            dto.username(), ex.getMostSpecificCause().getMessage());
                })
                .mapNotNull(UserMapper::toUserDto)
                .onErrorMap(DataIntegrityViolationException.class, ex -> {
                    String message = String.valueOf(ex.getMostSpecificCause().getMessage());
                    return toAlreadyExistsException(message);
                });
    }

    @Override
    public Mono<UserDto> updateUser(UpdateUserDto dto) {
        return currentUserProvider.getCurrentUser()
                .flatMap(userPrincipal ->
                        userRepository.findById(userPrincipal.getUser().getId())
                                .switchIfEmpty(Mono.error(new NotFoundException("Текущий пользователь не найден.")))
                                .flatMap(currentUser -> {
                                    String oldUsername = currentUser.getUsername();
                                    String oldEmail = currentUser.getEmail();
                                    if (oldUsername.equals(dto.username()) &&
                                            oldEmail.equals(dto.email())) {
                                        return Mono.just(currentUser);
                                    }
                                    currentUser.setUsername(dto.username());
                                    currentUser.setEmail(dto.email());
                                    return userRepository.save(currentUser)
                                            .doOnNext(updatedUser ->
                                                    log.info("""
                                                                    User with id={} - successfully updated:
                                                                    username - '{}' -> '{}',
                                                                    email - '{}' -> '{}'.""",
                                                            userPrincipal.getUser().getId(),
                                                            oldUsername, updatedUser.getUsername(),
                                                            oldEmail, updatedUser.getEmail()
                                                    )
                                            );
                                }))
                .mapNotNull(UserMapper::toUserDto)
                .onErrorMap(DataIntegrityViolationException.class, ex -> {
                    String message = String.valueOf(ex.getMostSpecificCause().getMessage());
                    return toAlreadyExistsException(message);
                });
    }

    @Override
    public Mono<UserDto> changeUserPassword(ChangeUserPasswordDto dto) {
        return currentUserProvider.getCurrentUser()
                .flatMap(userPrincipal ->
                        userRepository.findById(userPrincipal.getUser().getId())
                                .switchIfEmpty(Mono.error(new NotFoundException("Текущий пользователь не найден.")))
                                .flatMap(currentUser -> Mono.fromCallable(
                                                () -> passwordEncoder.encode(dto.password()))
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .doOnNext(currentUser::setPassword)
                                        .thenReturn(currentUser))
                                .flatMap(userRepository::save)
                                .doOnNext(updatedUser -> log.info(
                                        "User with id={} — password successfully changed.",
                                        updatedUser.getId()))
                                .mapNotNull(UserMapper::toUserDto)
                );
    }

    @Override
    public Mono<Void> updateLastLoginAt(UUID userId) {
        return databaseClient
                .sql("UPDATE users SET last_login_at = :login_time WHERE id = :user_id")
                .bind("login_time", Instant.now())
                .bind("user_id", userId)
                .fetch().rowsUpdated()
                .doOnNext(count -> {
                    if (count > 0) {
                        log.info("User with id='{}' - successfully logged.", userId);
                    } else {
                        log.warn("User with id='{}' - not found.", userId);
                    }
                })
                .doOnError(ex -> log.warn(
                        "Failed to update field \"last_login_at\" for user with id={}: {}.", userId, ex.getMessage()))
                .onErrorComplete()
                .then();
    }

    @Override
    public Mono<Page<UserFullDto>> getAllUsers(int page, int limit, String sortBy, String direction) {

        // validation
        page = Math.max(page, 0);
        limit = (limit <= 0 || limit > MAX_LIMIT) ? DEFAULT_LIMIT : limit;
        sortBy = (sortBy == null || !ALLOWED_SORT_VALUES.contains(sortBy)) ? DEFAULT_SORT_VALUE : sortBy;

        Sort.Direction curDirection =
                "DESC".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(Sort.Order.asc("role"), new Sort.Order(curDirection, sortBy));

        Pageable pageable = PageRequest.of(page, limit, sort);

        return userRepository.countByEnabledTrue()
                .flatMap(count ->
                        userRepository.findAllByEnabledTrue(pageable)
                                .map(UserMapper::toUserFullDto)
                                .collectList()
                                .map(list ->
                                        new PageImpl<>(list, pageable, count)
                                )
                );
    }

    @Override
    public Mono<Void> disableUser(UUID userId) {
        return currentUserProvider.getCurrentUser()
                .flatMap(userPrincipal ->
                        userRepository.findById(userId)
                                .switchIfEmpty(
                                        Mono.error(
                                                new NotFoundException("Пользователь с id=" + userId + " не найден.")
                                        )
                                )
                                .flatMap(currentUser -> {
                                    if (currentUser.getId().equals(userPrincipal.getUser().getId())) {
                                        return Mono.error(new AccessDeniedException(
                                                "Нельзя удалить самого себя."));
                                    }
                                    if (!currentUser.isEnabled()) {
                                        return Mono.empty();
                                    }
                                    currentUser.setEnabled(false);
                                    return userRepository.save(currentUser)
                                            .doOnNext(disabledUser ->
                                                    log.info(
                                                            "User '{}' with id={} - disabled by admin '{}' with id={}.",
                                                            disabledUser.getUsername(), disabledUser.getId(),
                                                            userPrincipal.getUser().getUsername(),
                                                            userPrincipal.getUser().getId()
                                                    )
                                            );
                                })
                ).then();
    }

    // private class method
    private AlreadyExistsException toAlreadyExistsException(String message) {
        if (message.contains("uk_users_username")) {
            return new AlreadyExistsException("username",
                    "Пользователь с таким именем уже существует.");
        }
        if (message.contains("uk_users_email")) {
            return new AlreadyExistsException("email",
                    "Пользователь с таким email уже существует.");
        }
        return new AlreadyExistsException("username",
                "Не удалось создать пользователя.");
    }
}
