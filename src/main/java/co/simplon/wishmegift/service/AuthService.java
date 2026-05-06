package co.simplon.wishmegift.service;

import org.springframework.stereotype.Service;

import co.simplon.wishmegift.dto.AuthDTO;
import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepositoryInjected) {
        this.userRepository = userRepositoryInjected;
    }

    public AuthDTO login(AuthDTO authDTO) {

        UserEntity user = this.userRepository.findByEmail(authDTO.getEmail());

        return new AuthDTO(user.getId(), user.getEmail(), user.getPassword());
    }

    public AuthDTO register(AuthDTO authDTO) {

        UserEntity user = this.userRepository.save(new UserEntity(authDTO.getEmail(), authDTO.getPassword()));

        return new AuthDTO(user.getId(), user.getEmail(), user.getPassword());
    }
}
