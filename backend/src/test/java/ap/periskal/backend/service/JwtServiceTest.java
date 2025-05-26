package ap.periskal.backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import ap.periskal.backend.exception.authentication.InvalidTokenException;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    @Mock
    private HttpServletRequest request;

    private String secretKey;
    private final long jwtExpiration = 1000 * 60 * 60;
    private final String userId = "user123";
    private final String name = "John Doe";
    private final String role = "ADMIN";
    private final List<String> products = List.of("product1", "product2");

    @BeforeEach
    void setUp() {
        secretKey = "dGhpc2lzYXNlY3JldGtleXdoaWNoaXNsb25nZXJ0aGFuMzJiZXl0ZXM=";
        ReflectionTestUtils.setField(jwtService, "secretKey", secretKey);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", jwtExpiration);
    }

    @Test
    void givenUserDetails_whenGenerateToken_thenTokenContainsCorrectClaims() {

        String token = jwtService.generateToken(userId, name, role, products);

        assertNotNull(token);
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secretKey)))
                .build()
                .parseClaimsJws(token)
                .getBody();

        assertEquals(userId, claims.getSubject());
        assertEquals(role, claims.get("role"));
        assertEquals(name, claims.get("name"));
        assertEquals(products, claims.get("products"));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void givenValidToken_whenExtractId_thenReturnsUserId() {

        String token = jwtService.generateToken(userId, name, role, products);

        String extractedId = jwtService.extractId(token);

        assertEquals(userId, extractedId);
    }

    @Test
    void givenValidToken_whenExtractRole_thenReturnsRole() {

        String token = jwtService.generateToken(userId, name, role, products);

        String extractedRole = jwtService.extractRole(token);

        assertEquals(role, extractedRole);
    }

    @Test
    void givenValidToken_whenExtractName_thenReturnsName() {

        String token = jwtService.generateToken(userId, name, role, products);

        String extractedName = jwtService.extractName(token);

        assertEquals(name, extractedName);
    }

    @Test
    void givenValidToken_whenExtractProducts_thenReturnsProductsList() {

        String token = jwtService.generateToken(userId, name, role, products);

        List<String> extractedProducts = jwtService.extractProducts(token);

        assertEquals(products, extractedProducts);
    }

    @Test
    void givenValidTokenWithNonListProducts_whenExtractProducts_thenReturnsEmptyList() {

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", role);
        extraClaims.put("name", name);
        extraClaims.put("products", "not-a-list");
        String token = Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userId)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(secretKey)), SignatureAlgorithm.HS256)
                .compact();

        List<String> extractedProducts = jwtService.extractProducts(token);

        assertEquals(Collections.emptyList(), extractedProducts);
    }

    @Test
    void givenValidTokenAndMatchingUserId_whenIsTokenValid_thenReturnsTrue() {

        String token = jwtService.generateToken(userId, name, role, products);

        boolean isValid = jwtService.isTokenValid(token, userId);

        assertTrue(isValid);
    }

    @Test
    void givenValidTokenAndMismatchedUserId_whenIsTokenValid_thenReturnsFalse() {

        String token = jwtService.generateToken(userId, name, role, products);

        boolean isValid = jwtService.isTokenValid(token, "wrongUserId");

        assertFalse(isValid);
    }

    @Test
    void givenExpiredToken_whenIsTokenValid_thenThrowsInvalidTokenException() {

        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 1);
        String token = jwtService.generateToken(userId, name, role, products);

        try {
            Thread.sleep(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertThrows(InvalidTokenException.class, () -> jwtService.isTokenValid(token, userId));
    }

    @Test
    void givenInvalidToken_whenExtractAllClaims_thenThrowsInvalidTokenException() {

        String invalidToken = "invalid.token.here";

        assertThrows(InvalidTokenException.class, () -> jwtService.extractAllClaims(invalidToken));
    }

    @Test
    void givenRequestWithTokenCookie_whenExtractTokenFromRequest_thenReturnsToken() {

        Cookie[] cookies = new Cookie[] { new Cookie("token", "validToken") };
        when(request.getCookies()).thenReturn(cookies);

        String token = jwtService.extractTokenFromRequest(request);

        assertEquals("validToken", token);
    }

    @Test
    void givenRequestWithNoCookies_whenExtractTokenFromRequest_thenReturnsNull() {

        when(request.getCookies()).thenReturn(null);

        String token = jwtService.extractTokenFromRequest(request);

        assertNull(token);
    }

    @Test
    void givenRequestWithNoTokenCookie_whenExtractTokenFromRequest_thenReturnsNull() {

        Cookie[] cookies = new Cookie[] { new Cookie("other", "value") };
        when(request.getCookies()).thenReturn(cookies);

        String token = jwtService.extractTokenFromRequest(request);

        assertNull(token);
    }
}