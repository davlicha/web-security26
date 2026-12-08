package ua.chnu.gym.auth;

import java.util.List;

/**
 * Відповідь на логін: JWT-токен + коротка інформація про користувача.
 */
public record AuthenticationResponse(String token, String email, String fullName, List<String> roles) {
}
