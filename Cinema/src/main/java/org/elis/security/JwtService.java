package org.elis.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.elis.model.Utente;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService 
{
    private static final String SECRET_KEY = "YourSuperSecretKeyForJWTAuthenticationWhichShouldBeLongEnoughAndComplexToAvoidBruteForceAttacks"; // Minimo 32 caratteri per HMAC SHA256

    private SecretKey getSignInKey() 
    {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Utente utente) 
    {
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("ruolo", utente.getRuolo().name());
        extraClaims.put("nome", utente.getNome());
        extraClaims.put("cognome", utente.getCognome());
        extraClaims.put("dataNascita", utente.getDataNascita().format(DateTimeFormatter.ISO_LOCAL_DATE));

        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(utente.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Claims extractAllClaims(String token) 
    {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) 
    {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractUsername(String token) 
    {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) 
    {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) 
    {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) 
    {
        return extractClaim(token, Claims::getExpiration);
    }

    public String extractRole(String token)
    {
        return extractClaim(token, claims -> claims.get("ruolo", String.class));
    }
}