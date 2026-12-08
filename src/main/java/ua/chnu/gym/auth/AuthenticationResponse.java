package ua.chnu.gym.auth;

import java.util.List;

/**
 * Відповідь на логін. У лабі 8 сюди додасться JWT-токен.
 */
public record AuthenticationResponse(String email, String fullName, List<String> roles) {
}
