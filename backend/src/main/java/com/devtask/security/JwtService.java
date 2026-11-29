
package com.devtask.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracao;
    private final String emissor;

    public JwtService(
            @Value("${jwt.secret}") String segredo,
            @Value("${jwt.expiration}") long expiracao,
            @Value("${jwt.issuer}") String emissor
    ) {

        byte[] bytes = Decoders.BASE64.decode(segredo);

        if (bytes.length != 32) {
            throw new IllegalArgumentException(
                    "A chave JWT deve possuir 256 bits"
            );
        }

        if (expiracao <= 0) {
            throw new IllegalArgumentException(
                    "A validade do JWT deve ser positiva"
            );
        }

        this.chave = Keys.hmacShaKeyFor(bytes);
        this.expiracao = expiracao;
        this.emissor = emissor;
    }

    public String gerarToken(Integer usuarioId) {

        if (usuarioId == null || usuarioId <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de usuario invalido"
            );
        }

        Instant agora = Instant.now();

        return Jwts.builder()
                .subject(usuarioId.toString())
                .issuer(emissor)
                .issuedAt(Date.from(agora))
                .expiration(
                        Date.from(agora.plusMillis(expiracao))
                )
                .signWith(chave, Jwts.SIG.HS256)
                .compact();
    }

    public Integer extrairUsuarioId(String token) {

        Claims claims = Jwts.parser()
                .verifyWith(chave)
                .requireIssuer(emissor)
                .sig()
                    .clear()
                    .add(Jwts.SIG.HS256)
                    .and()
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (claims.getExpiration() == null) {
            throw new IllegalArgumentException(
                    "Token sem data de expiracao"
            );
        }

        Integer usuarioId = Integer.valueOf(
                claims.getSubject()
        );

        if (usuarioId <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de usuario invalido"
            );
        }

        return usuarioId;
    }

    public long getExpiracaoEmSegundos() {
        return expiracao / 1000;
    }
}
