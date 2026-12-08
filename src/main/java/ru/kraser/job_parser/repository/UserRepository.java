package ru.kraser.job_parser.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import ru.kraser.job_parser.model.User;

import java.util.UUID;

public interface UserRepository extends ReactiveCrudRepository<User, UUID> {

    /*
        in UserService:

    return userRepository.save(user)
        .doOnNext(u -> u.setNewEntity(false));
     */
}
