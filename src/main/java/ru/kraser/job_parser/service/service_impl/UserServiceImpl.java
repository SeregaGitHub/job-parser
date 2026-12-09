package ru.kraser.job_parser.service.service_impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
// import reactor.core.scheduler.Schedulers;
import ru.kraser.job_parser.dto.CreateUserDto;
import ru.kraser.job_parser.dto.RegisterUserDto;
import ru.kraser.job_parser.dto.UserDto;
import ru.kraser.job_parser.enums.Role;
import ru.kraser.job_parser.mapper.UserMapper;
import ru.kraser.job_parser.repository.UserRepository;
import ru.kraser.job_parser.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    //private final PasswordEncoder passwordEncoder;

    @Override
    public Mono<UserDto> createUser(RegisterUserDto registerUserDto) {
        CreateUserDto createUserDto = UserMapper.toCreateUserDto(registerUserDto);
        return Mono.just(createUserDto)
                .mapNotNull(UserMapper::toUser)
                /*.flatMap(user -> Mono.fromCallable(
                                () -> passwordEncoder.encode(user.getPassword())
                        )
                        .subscribeOn(Schedulers.boundedElastic())
                        .doOnNext(user::setPassword)
                        .thenReturn(user))*/
                .doOnNext(user -> user.setRole(Role.USER))
                .flatMap(userRepository::save)
                .doOnNext(savedUser -> savedUser.setNewEntity(false))
                .mapNotNull(UserMapper::toUserDto);
    }
}
