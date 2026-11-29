
package com.devtask;

import com.devtask.security.JwtService;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.Instant;
import java.util.Date;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @Value("${jwt.secret}")
    private String segredo;

    @Value("${jwt.issuer}")
    private String emissor;

    @Value("${app.cors.allowed-origin:http://localhost:3000}")
    private String origemPermitida;

    private MockMvc mockMvc;

    private String tokenUsuario1;
    private String tokenUsuario2;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        tokenUsuario1 =
                "Bearer " + jwtService.gerarToken(1000);

        tokenUsuario2 =
                "Bearer " + jwtService.gerarToken(1010);
    }

    @Test
    void deveBloquearRotaSemToken() throws Exception {

        mockMvc.perform(get("/api/metas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro")
                        .value("Não autorizado"))
                .andExpect(header().string(
                        HttpHeaders.WWW_AUTHENTICATE,
                        "Bearer"
                ));
    }

    @Test
    void deveBloquearTokenInvalido() throws Exception {

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer token-invalido"
                        ))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void deveBloquearTokenAdulterado() throws Exception {

        String token = jwtService.gerarToken(1000);

        String[] partes = token.split("\\.");

        String assinatura = partes[2];

        char caractere =
                assinatura.charAt(0) == 'A'
                        ? 'B'
                        : 'A';

        String tokenAdulterado =
                partes[0] + "."
                        + partes[1] + "."
                        + caractere
                        + assinatura.substring(1);

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + tokenAdulterado
                        ))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveBloquearTokenExpirado() throws Exception {

        Instant agora = Instant.now();

        String token = Jwts.builder()
                .subject("1000")
                .issuer(emissor)
                .issuedAt(
                        Date.from(agora.minusSeconds(120))
                )
                .expiration(
                        Date.from(agora.minusSeconds(60))
                )
                .signWith(
                        Keys.hmacShaKeyFor(
                                Decoders.BASE64.decode(segredo)
                        ),
                        Jwts.SIG.HS256
                )
                .compact();

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        ))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveBloquearTokenDeUsuarioInexistente()
            throws Exception {

        String token = jwtService.gerarToken(
                Integer.MAX_VALUE
        );

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + token
                        ))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirRotaComTokenValido()
            throws Exception {

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void deveRetornarPerfilDoUsuarioAutenticado()
            throws Exception {

        mockMvc.perform(get("/api/usuarios/me")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1000))
                .andExpect(jsonPath("$.nome").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash")
                        .doesNotExist());
    }

    @Test
    void deveBloquearPerfilSemAutenticacao()
            throws Exception {

        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirConsultaDaPropriaMeta()
            throws Exception {

        mockMvc.perform(get("/api/metas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveBloquearConsultaDeMetaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(get("/api/metas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearAtualizacaoDeMetaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(put("/api/metas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulo": "Alteracao indevida",
                                    "categoriaId": 1,
                                    "prazo": "2027-12-30",
                                    "prioridade": 2,
                                    "tecnologiaIds": [1]
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearExclusaoDeMetaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(delete("/api/metas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveIsolarListagemDeMetas()
            throws Exception {

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.id == 1)]"
                ).isEmpty())
                .andExpect(jsonPath(
                        "$[?(@.id == 2)]"
                ).isNotEmpty());
    }

    @Test
    void deveBloquearConsultaDeTarefaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(get("/api/tarefas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearAtualizacaoDeTarefaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(put("/api/tarefas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulo": "Alteracao indevida",
                                    "prazo": "2027-12-30",
                                    "status": "CONCLUIDA",
                                    "minutos": 60
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearExclusaoDeTarefaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(delete("/api/tarefas/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearCadastroDeTarefaEmMetaAlheia()
            throws Exception {

        mockMvc.perform(post("/api/metas/1/tarefas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "titulo": "Tarefa indevida",
                                    "prazo": "2027-12-30",
                                    "status": "PENDENTE",
                                    "minutos": 0
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBloquearListagemDeTarefasDeMetaAlheia()
            throws Exception {

        mockMvc.perform(get("/api/metas/1/tarefas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveIsolarListagemGeralDeTarefas()
            throws Exception {

        mockMvc.perform(get("/api/tarefas")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario2
                        ))
                .andExpect(status().isOk())
                .andExpect(jsonPath(
                        "$[?(@.metaId == 1)]"
                ).isEmpty())
                .andExpect(jsonPath(
                        "$[?(@.metaId == 2)]"
                ).isNotEmpty());
    }

    @Test
    void deveBloquearAlteracoesDeCategorias()
            throws Exception {

        mockMvc.perform(post("/api/categorias")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Nova categoria"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(put("/api/categorias/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Categoria alterada"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/categorias/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearAlteracoesDeTecnologias()
            throws Exception {

        mockMvc.perform(post("/api/tecnologias")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Nova tecnologia"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/tecnologias/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        )
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Tecnologia alterada"}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/tecnologias/1")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearRotaNaoAutorizada()
            throws Exception {

        mockMvc.perform(get("/api/usuarios")
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isForbidden());
    }

    @Test
    void devePermitirCorsDeOrigemAutorizada()
            throws Exception {

        mockMvc.perform(options("/api/metas")
                        .header(
                                HttpHeaders.ORIGIN,
                                origemPermitida
                        )
                        .header(
                                HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                "POST"
                        )
                        .header(
                                HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                "Authorization, Content-Type"
                        ))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        origemPermitida
                ));
    }

    @Test
    void deveBloquearCorsDeOrigemNaoAutorizada()
            throws Exception {

        mockMvc.perform(options("/api/metas")
                        .header(
                                HttpHeaders.ORIGIN,
                                "https://origem-nao-autorizada.example"
                        )
                        .header(
                                HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                "POST"
                        ))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN
                ));
    }

    @Test
    void devePermitirRequisicaoCorsAutenticada()
            throws Exception {

        mockMvc.perform(get("/api/metas")
                        .header(
                                HttpHeaders.ORIGIN,
                                origemPermitida
                        )
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                tokenUsuario1
                        ))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        origemPermitida
                ));
    }
}
