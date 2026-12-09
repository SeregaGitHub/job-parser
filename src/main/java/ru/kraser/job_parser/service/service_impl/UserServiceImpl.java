package ru.kraser.job_parser.service.service_impl;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
// import reactor.core.scheduler.Schedulers;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.dto.UserDto;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.exception.AlreadyExistsException;
import ru.kraser.job_parser.mapper.UserMapper;
import ru.kraser.job_parser.repository.UserRepository;
import ru.kraser.job_parser.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    //private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<UserDto> createUser(CreateUserDto dto) {
        return Mono.just(dto)
                .mapNotNull(UserMapper::toUser)
                /*.flatMap(user -> Mono.fromCallable(
                                () -> passwordEncoder.encode(user.getPassword())
                        )
                        .subscribeOn(Schedulers.boundedElastic())
                        .doOnNext(user::setPassword)
                        .thenReturn(user))*/
                .doOnNext(user -> user.setRole(Role.USER))
                .flatMap(userRepository::save)
                .doOnNext(saved -> saved.setNewEntity(false))
                .mapNotNull(UserMapper::toUserDto)
                .onErrorMap(DataIntegrityViolationException.class, ex -> {
                    String message = ex.getMostSpecificCause().getMessage();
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
                });
    }
}
