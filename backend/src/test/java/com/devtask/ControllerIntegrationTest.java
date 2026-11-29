package com.devtask;

import com.devtask.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class ControllerIntegrationTest {
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private JwtService jwtService;
    private MockMvc mockMvc;
    private String authorization;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity()).build();
        authorization = "Bearer " + jwtService.gerarToken(1000);
    }

    @Test
    void deveCadastrarUsuario() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        String json = """
                {"nome":"Usuario Teste","email":"%s","senha":"Senha@123"}
                """.formatted(email);
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("Usuario Teste"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveRejeitarUsuarioInvalido() throws Exception {
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome":"","email":"email-invalido","senha":"123"}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveAutenticarUsuario() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nome":"Usuario Teste","email":"%s","senha":"Senha@123"}
                        """.formatted(email)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","senha":"Senha@123"}
                        """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(jwtService.getExpiracaoEmSegundos()))
                .andExpect(jsonPath("$.usuario.id").exists())
                .andExpect(jsonPath("$.usuario.nome").value("Usuario Teste"))
                .andExpect(jsonPath("$.usuario.email").value(email))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist())
                .andExpect(jsonPath("$.usuario.senhaHash").doesNotExist())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void deveListarCategorias() throws Exception {
        mockMvc.perform(get("/api/categorias").header("Authorization", authorization))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").exists()).andExpect(jsonPath("$[0].nome").exists());
    }

    @Test
    void deveBloquearCadastroCategoria() throws Exception {
        mockMvc.perform(post("/api/categorias").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":"Categoria %s"}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveBloquearCadastroCategoriaInvalida() throws Exception {
        mockMvc.perform(post("/api/categorias").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":""}
                        """))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarTecnologias() throws Exception {
        mockMvc.perform(get("/api/tecnologias").header("Authorization", authorization))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").exists()).andExpect(jsonPath("$[0].nome").exists());
    }

    @Test
    void deveBloquearCadastroTecnologia() throws Exception {
        mockMvc.perform(post("/api/tecnologias").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome":"Tecnologia %s"}
                        """.formatted(UUID.randomUUID())))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarMetas() throws Exception {
        mockMvc.perform(get("/api/metas").header("Authorization", authorization))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].titulo").exists()).andExpect(jsonPath("$[0].progresso").exists());
    }

    @Test
    void deveCadastrarMeta() throws Exception {
        mockMvc.perform(post("/api/metas").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Meta de teste HTTP","categoriaId":1,"prazo":"2027-12-30","prioridade":3,"tecnologiaIds":[1,2,3]}
                        """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.titulo").value("Meta de teste HTTP"))
                .andExpect(jsonPath("$.progresso").value(0))
                .andExpect(jsonPath("$.tecnologias.length()").value(3));
    }

    @Test
    void deveListarTarefasPorMeta() throws Exception {
        mockMvc.perform(get("/api/metas/1/tarefas").header("Authorization", authorization))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].metaId").value(1));
    }

    @Test
    void deveCadastrarTarefa() throws Exception {
        mockMvc.perform(post("/api/metas/1/tarefas").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Tarefa de teste HTTP","prazo":"2027-01-20","status":"PENDENTE","minutos":0}
                        """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.metaId").value(1)).andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.minutos").value(0)).andExpect(jsonPath("$.criadaEm").exists());
    }

    @Test
    void deveRejeitarTarefaComMinutosNegativos() throws Exception {
        mockMvc.perform(post("/api/metas/1/tarefas").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Tarefa invalida","prazo":"2027-01-20","status":"PENDENTE","minutos":-10}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveAtualizarTarefa() throws Exception {
        mockMvc.perform(put("/api/tarefas/2").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Tarefa atualizada","prazo":"2027-01-20","status":"CONCLUIDA","minutos":60}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CONCLUIDA"))
                .andExpect(jsonPath("$.minutos").value(60));
    }

    @Test
    void deveExcluirTarefa() throws Exception {
        mockMvc.perform(delete("/api/tarefas/2").header("Authorization", authorization))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
    }
}
