package com.complisutra.authentication.security.provider;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.ComplisutraConstants.AUTHORITIES_KEY;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret.key}")
    private String secretKey;

    @Value("${jwt.id}")
    private String jwtID;

    @Value("${jwt.issuer}")
    private String jwtIssuer;

    @Value("${jwt.token.expireInMinutes}")
    private int tokenExpire;

    // generate JWT token
    public String generateToken(Authentication authentication){

        String username = authentication.getName();

        final String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));

        String token = Jwts.builder()
                .subject(username)
                .claim(AUTHORITIES_KEY, authorities)
                .issuedAt(new Date())
                .id(jwtID)
                .issuer(jwtIssuer)
                .expiration(new Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(tokenExpire)))
                .signWith(key())
                .compact();

        return token;
    }

    private Key key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    // get username from JWT token
    public String getUsername(String token){

        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // validate JWT token
    public boolean validateToken(String token){
        Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parse(token);
        return true;

    }


}
