package ua.chnu.gym.user;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Створює демонстраційних користувачів, якщо їх ще немає в БД.
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class UserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createIfMissing("Ivan", "Petrenko", "coach@gym.ua", "coach", Role.ADMIN);
        createIfMissing("Olena", "Koval", "client@gym.ua", "client", Role.USER);
        createIfMissing("Taras", "Bondar", "owner@gym.ua", "owner", Role.SUPERADMIN);
    }

    private void createIfMissing(String firstName, String lastName, String email, String password, Role role) {
        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }
        userRepository.save(User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(password))
                .enabled(true)
                .accountLocked(false)
                .roles(List.of(role))
                .build());
    }
}
