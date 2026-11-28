package com.metroops360.demo.service;
import com.metroops360.demo.dto.LoginRequest;
import com.metroops360.demo.dto.LoginResponse;
import com.metroops360.demo.entity.User;
import com.metroops360.demo.repository.UserRepository;
import com.metroops360.demo.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
@Service
public class AuthService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    public AuthService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }
    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        return new LoginResponse(
                jwtService.generateToken(
                        user.getUsername(),
                        user.getRole()
                ),
                user.getUsername(),
                user.getRole()
        );
    }
}
