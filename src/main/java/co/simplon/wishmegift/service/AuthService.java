package co.simplon.wishmegift.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import co.simplon.wishmegift.dto.AuthDTO;
import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepositoryInjected, PasswordEncoder passwordEncoderInjected) {
        this.userRepository = userRepositoryInjected;
        this.passwordEncoder = passwordEncoderInjected;
    }

    public AuthDTO login(AuthDTO authDTO) {

        UserEntity user = this.userRepository.findByEmail(authDTO.getEmail());
        if (user == null || !passwordEncoder.matches(authDTO.getPassword(), user.getPassword())) {
            return null;
        }
        return new AuthDTO(user.getId(), user.getEmail(), null);
    }

    public AuthDTO register(AuthDTO authDTO) {

        if (authDTO.getPassword() == null
                || !authDTO.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{12,}$")) {
            return null;
        }

        String hashedPassword = this.passwordEncoder.encode(authDTO.getPassword());
        UserEntity user = this.userRepository.save(new UserEntity(authDTO.getEmail(), hashedPassword));

        return new AuthDTO(user.getId(), user.getEmail(), user.getPassword());
    }
}
