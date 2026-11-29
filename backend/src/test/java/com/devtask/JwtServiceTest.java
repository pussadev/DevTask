
package com.devtask;

import com.devtask.security.JwtService;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final long EXPIRACAO = 3600000L;
    private static final String EMISSOR = "devtask";

    private JwtService jwtService;
    private byte[] chave;
    private String segredo;

    @BeforeEach
    void configurar() {

        chave = new byte[32];

        new SecureRandom().nextBytes(chave);

        segredo = Base64.getEncoder()
                .encodeToString(chave);

        jwtService = new JwtService(
                segredo,
                EXPIRACAO,
                EMISSOR
        );
    }

    @Test
    void deveGerarTokenValido() {

        String token = jwtService.gerarToken(1000);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void deveExtrairUsuarioIdDoToken() {

        String token = jwtService.gerarToken(1000);

        Integer usuarioId =
                jwtService.extrairUsuarioId(token);

        assertEquals(
                Integer.valueOf(1000),
                usuarioId
        );
    }

    @Test
    void deveRetornarExpiracaoEmSegundos() {

        assertEquals(
                3600L,
                jwtService.getExpiracaoEmSegundos()
        );
    }

    @Test
    void deveRejeitarTokenInvalido() {

        assertThrows(
                JwtException.class,
                () -> jwtService.extrairUsuarioId(
                        "token-invalido"
                )
        );
    }

    @Test
    void deveRejeitarTokenAdulterado() {

        String token = jwtService.gerarToken(1000);

        String[] partes = token.split("\\.");

        String assinatura = partes[2];

        char primeiroCaractere =
                assinatura.charAt(0) == 'A'
                        ? 'B'
                        : 'A';

        String assinaturaAdulterada =
                primeiroCaractere
                        + assinatura.substring(1);

        String tokenAdulterado =
                partes[0] + "."
                        + partes[1] + "."
                        + assinaturaAdulterada;

        assertThrows(
                JwtException.class,
                () -> jwtService.extrairUsuarioId(
                        tokenAdulterado
                )
        );
    }

    @Test
    void deveRejeitarTokenExpirado() {

        Instant agora = Instant.now();

        String token = Jwts.builder()
                .subject("1000")
                .issuer(EMISSOR)
                .issuedAt(
                        Date.from(agora.minusSeconds(120))
                )
                .expiration(
                        Date.from(agora.minusSeconds(60))
                )
                .signWith(
                        Keys.hmacShaKeyFor(chave),
                        Jwts.SIG.HS256
                )
                .compact();

        assertThrows(
                ExpiredJwtException.class,
                () -> jwtService.extrairUsuarioId(token)
        );
    }

    @Test
    void deveRejeitarTokenComEmissorIncorreto() {

        JwtService outroServico = new JwtService(
                segredo,
                EXPIRACAO,
                "outro-sistema"
        );

        String token =
                outroServico.gerarToken(1000);

        assertThrows(
                JwtException.class,
                () -> jwtService.extrairUsuarioId(token)
        );
    }

    @Test
    void deveRejeitarTokenComChaveDiferente() {

        byte[] outraChave = new byte[32];

        new SecureRandom().nextBytes(outraChave);

        String outroSegredo = Base64.getEncoder()
                .encodeToString(outraChave);

        JwtService outroServico = new JwtService(
                outroSegredo,
                EXPIRACAO,
                EMISSOR
        );

        String token =
                outroServico.gerarToken(1000);

        assertThrows(
                JwtException.class,
                () -> jwtService.extrairUsuarioId(token)
        );
    }

    @Test
    void deveRejeitarUsuarioIdInvalido() {

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.gerarToken(null)
        );
    }

    @Test
    void deveRejeitarChaveComTamanhoInvalido() {

        String chaveInvalida = Base64.getEncoder()
                .encodeToString(new byte[16]);

        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService(
                        chaveInvalida,
                        EXPIRACAO,
                        EMISSOR
                )
        );
    }

    @Test
    void deveRejeitarExpiracaoInvalida() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService(
                        segredo,
                        0L,
                        EMISSOR
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new JwtService(
                        segredo,
                        -1000L,
                        EMISSOR
                )
        );
    }

    @Test
    void deveRejeitarTokenSemExpiracao() {

        String token = Jwts.builder()
                .subject("1000")
                .issuer(EMISSOR)
                .issuedAt(new Date())
                .signWith(
                        Keys.hmacShaKeyFor(chave),
                        Jwts.SIG.HS256
                )
                .compact();

        assertThrows(
                IllegalArgumentException.class,
                () -> jwtService.extrairUsuarioId(token)
        );
    }
}
