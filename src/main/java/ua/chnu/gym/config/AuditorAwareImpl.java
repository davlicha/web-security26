package ua.chnu.gym.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ua.chnu.gym.user.User;

import java.util.Optional;

/**
 * Визначає автора змін для полів @CreatedBy / @LastModifiedBy.
 * Після лаби 9 користувача в SecurityContext кладе JwtFilter,
 * тому автор — це email із JWT-токена (claim "sub").
 */
public class AuditorAwareImpl implements AuditorAware<String> {

    public static final String SYSTEM = "system";

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.of(SYSTEM);
        }
        if (authentication.getPrincipal() instanceof User user) {
            return Optional.of(user.getEmail());
        }
        return Optional.of(authentication.getName());
    }
}
