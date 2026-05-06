package co.simplon.wishmegift.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        return this.authService.login(authDTO);
    }

    @PostMapping("/register")
    public AuthDTO register(@RequestBody AuthDTO authDTO) {

        return this.authService.register(authDTO);
    }

}
