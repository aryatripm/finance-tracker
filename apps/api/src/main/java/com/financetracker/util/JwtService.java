package com.financetracker.util;

import com.financetracker.features.user.model.User;
import com.financetracker.features.role.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class JwtService {

    @Value("${application.security.jwt.secret-key}")
    private String secretKey;
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;
    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpiration;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    private Map<String, Object> buildExtraClaims(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        if (userDetails instanceof User user) {
            claims.put("email", user.getEmail());

            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                List<Map<String, Object>> rolesList = new ArrayList<>();
                for (Role role : user.getRoles()) {
                    if (role == null) continue;

                    Map<String, Object> roleMap = new HashMap<>();
                    roleMap.put("id", role.getId() != null ? role.getId().toString() : null);
                    roleMap.put("name", role.getName());

                    List<Map<String, Object>> modules = new ArrayList<>();
                    if (role.getModulePermissions() != null) {
                        for (var rmp : role.getModulePermissions()) {
                            if (rmp == null || rmp.getModule() == null || rmp.getPermissions() == null) continue;

                            Map<String, Object> moduleMap = new HashMap<>();
                            moduleMap.put("name", rmp.getModule().getName());
                            moduleMap.put("permissions", rmp.getPermissions().stream()
                                    .map(Enum::name)
                                    .map(String::toLowerCase)
                                    .collect(Collectors.toList()));
                            modules.add(moduleMap);
                        }
                    }
                    roleMap.put("modules", modules);
                    rolesList.add(roleMap);
                }
                claims.put("roles", rolesList);
                if (!rolesList.isEmpty()) {
                    claims.put("role", rolesList.get(0));
                }
            }
        }
        return claims;
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        String subject = userDetails.getUsername();
        if (userDetails instanceof User user) {
            subject = user.getId().toString();
        }

        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String generateToken(UserDetails userDetails) {
        return buildToken(buildExtraClaims(userDetails), userDetails, jwtExpiration);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        // Merge default custom claims with user provided extraClaims
        Map<String, Object> claims = buildExtraClaims(userDetails);
        claims.putAll(extraClaims);
        return buildToken(claims, userDetails, jwtExpiration);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(buildExtraClaims(userDetails), userDetails, refreshExpiration);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String subject = extractUsername(token);
        if (userDetails instanceof User user) {
            return (subject.equals(user.getId().toString())) && !isTokenExpired(token);
        }
        return (subject.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
