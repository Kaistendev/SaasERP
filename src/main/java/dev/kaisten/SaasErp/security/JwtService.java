package dev.kaisten.SaasErp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Spring Security service responsible for JWT generation, validation, and claim extraction.
 *
 * <p>Tokens are signed with HMAC-SHA256 using a Base64-encoded secret key
 * injected from {@code application.security.jwt.secret-key}.
 *
 * <p>Extended claims added to every token beyond the standard ones:
 * <ul>
 *   <li>{@code firstName} — reduces a round-trip to the DB on the frontend.</li>
 *   <li>{@code lastName}  — same rationale.</li>
 *   <li>{@code roles}     — granted authorities, avoiding a UserDetails reload per request.</li>
 * </ul>
 */
@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}")
    private String secretKey;

    @Value("${application.security.jwt.expiration:86400000}")
    private long jwtExpiration; // default 1 day

    /**
     * Extracts the {@code sub} (subject) claim, which holds the user's email/username.
     *
     * @param token a signed JWT compact string.
     * @return the username embedded in the token subject.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Generic claim extractor using a resolver function.
     *
     * @param <T>            the type of the claim value.
     * @param token          a signed JWT compact string.
     * @param claimsResolver function to apply on the parsed {@link Claims} map.
     * @return the extracted claim value.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates a JWT for the given user with no additional custom claims.
     *
     * @param userDetails the authenticated user principal.
     * @return a signed JWT compact string.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a JWT with additional custom claims merged into the payload.
     *
     * @param extraClaims a map of custom claims to embed (e.g. {@code role}).
     * @param userDetails the authenticated user principal.
     * @return a signed JWT compact string.
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        // Inject extended claims when the principal is our custom UserDetails implementation
        if (userDetails instanceof CustomUserDetails customUserDetails) {
            extraClaims.put("firstName", customUserDetails.getUser().getFirstName());
            extraClaims.put("lastName", customUserDetails.getUser().getLastName());
            extraClaims.put("roles", customUserDetails.getAuthorities());
        }

        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Validates a JWT against the given user's credentials.
     *
     * @param token       the JWT to validate.
     * @param userDetails the expected user principal.
     * @return {@code true} if the token subject matches the username and the token is not expired.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Parses and verifies the JWT signature, returning the full {@link Claims} payload.
     * Throws a {@link io.jsonwebtoken.JwtException} subtype if the token is invalid or tampered.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Decodes the Base64 secret and builds an HMAC-SHA256 signing key. */
    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
