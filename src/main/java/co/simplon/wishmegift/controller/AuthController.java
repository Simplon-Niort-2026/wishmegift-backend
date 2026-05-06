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

    /**
     * Authenticates a user with the provided credentials.
     *
     * @param authDTO credentials sent by the client
     * @return authenticated user data returned by the authentication service
     * @throws ResponseStatusException with HTTP 401 when the credentials are invalid
     */
    @PostMapping("/login")
    public AuthDTO login(@RequestBody AuthDTO authDTO) {

        AuthDTO loggedDTO = this.authService.login(authDTO);
        if (loggedDTO == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return loggedDTO;
    }

    /**
     * Registers a new user account.
     *
     * @param authDTO registration data sent by the client
     * @return registered user data returned by the authentication service
     * @throws ResponseStatusException with HTTP 400 when the password format is invalid
     */
    @PostMapping("/register")
    public AuthDTO register(@RequestBody AuthDTO authDTO) {

        AuthDTO registeredDTO = this.authService.register(authDTO);
        if (registeredDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid registration data");
        }

        return registeredDTO;
    }

}
