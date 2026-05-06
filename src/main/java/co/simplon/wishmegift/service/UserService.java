package co.simplon.wishmegift.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepositoryInjected) {
        this.userRepository = userRepositoryInjected;
    }

    public Optional<UserEntity> findById(Long userId) {

        return this.userRepository.findById(userId);
    }
}
