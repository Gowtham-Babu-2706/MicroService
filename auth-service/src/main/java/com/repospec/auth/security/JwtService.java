package com.repospec.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    @Value("${app.jwt.private-key-location}")
    private Resource privateKeyResource;

    @Value("${app.jwt.public-key-location}")
    private Resource publicKeyResource;

    @Value("${app.jwt.expiration}")
    private long expiration;

    private PrivateKey privateKey;
    public PublicKey publicKey;

    @PostConstruct
    public void init() throws Exception {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        String privatePem = new String (privateKeyResource.getInputStream().readAllBytes());
        String publicPem = new String(publicKeyResource.getInputStream().readAllBytes());

        String privateContent = privatePem.replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "").replaceAll("\\s", "");
        String publicContent = publicPem.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").replaceAll("\\s", "");

        byte[] privateBytes = Base64.getDecoder().decode(privateContent);
        byte[] publicBytes = Base64.getDecoder().decode(publicContent);

        privateKey = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));
        publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(publicBytes));
    }

    public String generateToken(String userid,String username)
    {
        Map<String,Object> claims = new HashMap<>();
        claims.put("Username",username);
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .subject(userid)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expiration))
                .signWith(privateKey,Jwts.SIG.RS256)
                .compact();
    }

    public String extractUserId(String token)
    {
        return extractAllClaims(token).getSubject();
    }

    public Claims extractAllClaims(String token)
    {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValidToken(String token)
    {
        try {
            Claims claims = extractAllClaims(token);
            return claims.getSubject()!=null &&  !claims.getSubject().isBlank() &&claims.getExpiration()!=null && claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }


}
