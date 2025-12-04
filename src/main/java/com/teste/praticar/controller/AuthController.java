package com.teste.praticar.controller;

import com.teste.praticar.config.TokenConfig;
import com.teste.praticar.dto.request.LoginRequest;
import com.teste.praticar.dto.request.RegisterRequest;
import com.teste.praticar.dto.response.LoginResponse;
import com.teste.praticar.dto.response.RegisterResponse;
import com.teste.praticar.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.teste.praticar.service.AuthService;

@RequestMapping(name = "/auth")
@RestController
public class AuthController {

    private final AuthService service;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final TokenConfig tokenConfig;

    public AuthController(AuthService service, AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, TokenConfig tokenConfig) {
        this.service = service;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.tokenConfig = tokenConfig;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody RegisterRequest request){
        User save = new User();
        save.setNome(request.nome());
        save.setEmail(request.email());
        save.setSenha(passwordEncoder.encode(request.senha()));
        User saved = service.register(save);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegisterResponse(saved.getId(), saved.getNome(), saved.getEmail()));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login (@RequestBody LoginRequest request){
        UsernamePasswordAuthenticationToken userAndPass = new UsernamePasswordAuthenticationToken(request.email(), request.senha());
        Authentication authentication = authenticationManager.authenticate(userAndPass);

        User user = (User) authentication.getPrincipal();
        String token = tokenConfig.generateToken(user);

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(new LoginResponse(user.getEmail(), token));



    }
}
