package ua.chnu.gym;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;
import ua.chnu.gym.jwt.JwtService;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 8: генерація та перевірка JWT без Spring-контексту.
 */
class JwtServiceTests {

    private static final String SECRET =
            "c3VwZXItc2VjcmV0LWtleS1mb3ItZ3ltLXNlY3VyaXR5LWxhYnMtand0LXRlc3RzLW11c3QtYmUtbG9uZy1lbm91Z2g=";
    private static final String OTHER_SECRET =
            "YW5vdGhlci1zZWNyZXQta2V5LWZvci1neW0tc2VjdXJpdHktbGFicy1qd3QtdGVzdHMtbXVzdC1iZS1sb25nLWVub3U=";

    private final JwtService jwtService = new JwtService(SECRET, 60_000);

    @Test
    void tokenContainsEmailAsSubject() {
        String token = jwtService.generateToken(TestUsers.COACH_USER);
        assertEquals("coach@gym.ua", jwtService.extractUsername(token));
    }

    @Test
    void tokenContainsAuthoritiesAndExtraClaims() {
        String token = jwtService.generateToken(Map.of("fullName", "Ivan Petrenko"), TestUsers.COACH_USER);

        assertEquals("Ivan Petrenko", jwtService.extractClaim(token, c -> c.get("fullName", String.class)));
        assertEquals(List.of("ROLE_ADMIN"), jwtService.extractClaim(token, c -> c.get("authorities", List.class)));
    }

    @Test
    void tokenIsValidForItsOwner() {
        String token = jwtService.generateToken(TestUsers.CLIENT_USER);
        assertTrue(jwtService.isTokenValid(token, TestUsers.CLIENT_USER));
    }

    @Test
    void tokenIsNotValidForAnotherUser() {
        String token = jwtService.generateToken(TestUsers.CLIENT_USER);
        assertFalse(jwtService.isTokenValid(token, TestUsers.COACH_USER));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(SECRET, -1_000);
        String token = shortLived.generateToken(TestUsers.OWNER_USER);
        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(token, TestUsers.OWNER_USER));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        String forged = new JwtService(OTHER_SECRET, 60_000).generateToken(TestUsers.COACH_USER);
        assertThrows(SignatureException.class, () -> jwtService.extractUsername(forged));
    }
}
