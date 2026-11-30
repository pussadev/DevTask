package com.devtask;

import com.devtask.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class EstruturaDadosIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    private String tokenAna;
    private String tokenBruno;

    @BeforeEach
    void configurar() {

        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        tokenAna = "Bearer " +
                jwtService.gerarToken(1000);

        tokenBruno = "Bearer " +
                jwtService.gerarToken(1010);
    }

    @Test
    void deveListarFilaDoUsuario() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/fila")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].status")
                        .value("PENDENTE"));
    }

    @Test
    void deveConsultarProximaTarefa() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/fila/proxima")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void deveExcluirTarefasConcluidasDaFila() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/fila")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[?(@.status == 'CONCLUIDA')]")
                                .isEmpty()
                );
    }

    @Test
    void deveIsolarFilaEntreUsuarios() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/fila")
                        .header("Authorization", tokenBruno)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(
                        jsonPath("$[?(@.metaId == 1)]")
                                .isEmpty()
                );
    }

    @Test
    void deveConcluirProximaTarefa() throws Exception {

        mockMvc.perform(
                patch("/api/tarefas/fila/concluir")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.status")
                        .value("CONCLUIDA"));

        mockMvc.perform(
                get("/api/tarefas/2")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("CONCLUIDA"));
    }

    @Test
    void deveAtualizarProgressoDaMetaAoConcluirFila()
            throws Exception {

        mockMvc.perform(
                patch("/api/tarefas/fila/concluir")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/metas/1")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progresso").value(100));
    }

    @Test
    void deveRemoverTarefaConcluidaDaFila()
            throws Exception {

        mockMvc.perform(
                patch("/api/tarefas/fila/concluir")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk());

        mockMvc.perform(
                get("/api/tarefas/fila")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$[?(@.id == 2)]").isEmpty()
                );
    }

    @Test
    void deveRetornar404QuandoFilaEstiverVazia()
            throws Exception {

        String tokenClara = "Bearer " +
                jwtService.gerarToken(1020);

        mockMvc.perform(
                get("/api/tarefas/fila/proxima")
                        .header("Authorization", tokenClara)
        )
                .andExpect(status().isNotFound());

        mockMvc.perform(
                patch("/api/tarefas/fila/concluir")
                        .header("Authorization", tokenClara)
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarTarefaPorTitulo() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca")
                        .param("titulo", "ENDPOINTS")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void deveRetornarListaVaziaQuandoBuscaNaoEncontrar()
            throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca")
                        .param("titulo", "xyz_inexistente_123")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deveRejeitarBuscaComTituloVazio() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca")
                        .param("titulo", " ")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveBuscarTarefaPorIdComBuscaBinaria()
            throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca-binaria/1")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void deveImpedirBuscaBinariaDeOutroUsuario()
            throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca-binaria/1")
                        .header("Authorization", tokenBruno)
        )
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRejeitarIdInvalidoNaBuscaBinaria()
            throws Exception {

        mockMvc.perform(
                get("/api/tarefas/busca-binaria/0")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveOrdenarTarefasPorPrazo() throws Exception {

        mockMvc.perform(
                get("/api/tarefas/ordenadas")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void deveOrdenarMetasDoUsuario() throws Exception {

        mockMvc.perform(
                get("/api/metas/ordenadas")
                        .header("Authorization", tokenAna)
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(
                        jsonPath("$[?(@.id == 2)]").isEmpty()
                );
    }

    @Test
    void deveProtegerEndpointsDeEstruturaDados()
            throws Exception {

        String[] rotas = {
                "/api/tarefas/fila",
                "/api/tarefas/fila/proxima",
                "/api/tarefas/busca?titulo=Java",
                "/api/tarefas/busca-binaria/1",
                "/api/tarefas/ordenadas",
                "/api/metas/ordenadas"
        };

        for (String rota : rotas) {

            mockMvc.perform(get(rota))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(
                patch("/api/tarefas/fila/concluir")
        )
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirCorsParaMetodoPatch()
            throws Exception {

        mockMvc.perform(
                options("/api/tarefas/fila/concluir")
                        .header(
                                "Origin",
                                "http://localhost:3000"
                        )
                        .header(
                                "Access-Control-Request-Method",
                                "PATCH"
                        )
                        .header(
                                "Access-Control-Request-Headers",
                                "Authorization"
                        )
        )
                .andExpect(status().isOk())
                .andExpect(
                        header().string(
                                "Access-Control-Allow-Origin",
                                "http://localhost:3000"
                        )
                );
    }
}