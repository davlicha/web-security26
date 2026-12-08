package ua.chnu.gym.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import ua.chnu.gym.jwt.JwtService;
import ua.chnu.gym.user.User;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        // кидає AuthenticationException, якщо email/пароль неправильні
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = (User) auth.getPrincipal();
        String token = jwtService.generateToken(Map.of("fullName", user.getFullName()), user);

        return new AuthenticationResponse(
                token,
                user.getEmail(),
                user.getFullName(),
                user.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }
}
