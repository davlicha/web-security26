package ua.chnu.gym;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ua.chnu.gym.user.Role;
import ua.chnu.gym.user.User;
import ua.chnu.gym.user.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Ті самі користувачі, що створює UserInitializer, але для замоканого UserRepository.
 */
public final class TestUsers {

    public static final String COACH = "coach@gym.ua";
    public static final String CLIENT = "client@gym.ua";
    public static final String OWNER = "owner@gym.ua";

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder(4);

    public static final User COACH_USER = user("Ivan", "Petrenko", COACH, "coach", Role.ADMIN);
    public static final User CLIENT_USER = user("Olena", "Koval", CLIENT, "client", Role.USER);
    public static final User OWNER_USER = user("Taras", "Bondar", OWNER, "owner", Role.SUPERADMIN);

    private TestUsers() {
    }

    public static void stub(UserRepository repository) {
        when(repository.findByEmail(anyString())).thenReturn(Optional.empty());
        for (User u : List.of(COACH_USER, CLIENT_USER, OWNER_USER)) {
            when(repository.findByEmail(u.getEmail())).thenReturn(Optional.of(u));
        }
    }

    private static User user(String first, String last, String email, String password, Role role) {
        return User.builder()
                .id(email)
                .firstName(first)
                .lastName(last)
                .email(email)
                .password(ENCODER.encode(password))
                .enabled(true)
                .accountLocked(false)
                .roles(List.of(role))
                .build();
    }
}
