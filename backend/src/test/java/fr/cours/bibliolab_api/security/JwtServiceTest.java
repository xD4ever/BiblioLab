package fr.cours.bibliolab_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "secret-de-test-secret-de-test-secret-de-test";

    private final JwtService jwtService = new JwtService(SECRET, 60);

    @Test
    void generateToken_containsSubjectAndRole() {
        String token = jwtService.generateToken("admin", "ADMIN");

        Claims claims = jwtService.parse(token);

        assertThat(claims.getSubject()).isEqualTo("admin");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
    }

    @Test
    void parse_expiredToken_throwsExpiredJwtException() {
        String expired = new JwtService(SECRET, -1).generateToken("admin", "ADMIN");

        assertThatThrownBy(() -> jwtService.parse(expired))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void parse_invalidSignature_throwsJwtException() {
        String[] parts = jwtService.generateToken("admin", "ADMIN").split("\\.");
        String forged = parts[0] + "." + parts[1] + ".signature-invalide";

        assertThatThrownBy(() -> jwtService.parse(forged))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void parse_tokenSignedWithAnotherSecret_throwsJwtException() {
        String foreign = new JwtService("un-autre-secret-un-autre-secret-un-autre", 60).generateToken("admin", "ADMIN");

        assertThatThrownBy(() -> jwtService.parse(foreign))
                .isInstanceOf(JwtException.class);
    }
}
