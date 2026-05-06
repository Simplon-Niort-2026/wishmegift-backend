package co.simplon.wishmegift.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import co.simplon.wishmegift.dto.AuthDTO;
import co.simplon.wishmegift.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthDTO login(@RequestBody AuthDTO authDTO) {

        AuthDTO loggedDTO = this.authService.login(authDTO);
        if (loggedDTO == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return loggedDTO;
    }

    @PostMapping("/register")
    public AuthDTO register(@RequestBody AuthDTO authDTO) {

        AuthDTO registeredDTO = this.authService.register(authDTO);
        if (registeredDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password format");
        }

        return registeredDTO;
    }

}
