
package com.devtask;

import com.devtask.dto.*;
import com.devtask.model.StatusTarefa;
import com.devtask.repository.UsuarioRepository;
import com.devtask.service.*;
import com.devtask.security.JwtService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.devtask.exception.ConflitoException;
import com.devtask.exception.CredenciaisInvalidasException;
import com.devtask.exception.RecursoNaoEncontradoException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ServiceIntegrationTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private TecnologiaService tecnologiaService;

    @Autowired
    private MetaService metaService;

    @Autowired
    private TarefaService tarefaService;

    private String gerarEmail() {
        return UUID.randomUUID() + "@example.test";
    }

    @Test
    void deveCadastrarUsuarioComSenhaProtegida() {

        String email = gerarEmail();

        var usuario = usuarioService.cadastrar(
                new UsuarioRequestDTO(
                        "Usuario Teste",
                        email,
                        "Senha@123"
                )
        );

        assertNotNull(usuario.id());
        assertEquals(email, usuario.email());

        var entidade = usuarioRepository
                .findByEmail(email)
                .orElseThrow();

        assertNotEquals(
                "Senha@123",
                entidade.getSenhaHash()
        );

        assertTrue(
                entidade.getSenhaHash().startsWith("$2")
        );
    }

    @Test
    void deveRejeitarEmailDuplicado() {

        var dto = new UsuarioRequestDTO(
                "Usuario Teste",
                gerarEmail(),
                "Senha@123"
        );

        usuarioService.cadastrar(dto);

        assertThrows(
                ConflitoException.class,
                () -> usuarioService.cadastrar(dto)
        );
    }

    @Test
    void deveAutenticarUsuario() {

        String email = gerarEmail();

        var usuario = usuarioService.cadastrar(
                new UsuarioRequestDTO(
                        "Usuario Teste",
                        email,
                        "Senha@123"
                )
        );

        var autenticado = authService.autenticar(
                new LoginRequestDTO(
                        email,
                        "Senha@123"
                )
        );

        assertNotNull(autenticado.token());
        assertFalse(autenticado.token().isBlank());
        assertEquals("Bearer", autenticado.tipo());
        assertEquals(Long.valueOf(jwtService.getExpiracaoEmSegundos()), autenticado.expiresIn());
        assertTrue(autenticado.expiresIn() > 0);
        assertNotNull(autenticado.usuario());
        assertEquals(usuario.id(), autenticado.usuario().id());
        assertEquals(usuario.nome(), autenticado.usuario().nome());
        assertEquals(email, autenticado.usuario().email());
        assertEquals(usuario.id(), jwtService.extrairUsuarioId(autenticado.token()));
    }

    @Test
    void deveRejeitarSenhaIncorreta() {

        String email = gerarEmail();

        usuarioService.cadastrar(
                new UsuarioRequestDTO(
                        "Usuario Teste",
                        email,
                        "Senha@123"
                )
        );

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> authService.autenticar(
                        new LoginRequestDTO(
                                email,
                                "SenhaErrada"
                        )
                )
        );
    }

    @Test
    void deveExecutarCrudCategoria() {

        String nome = "Categoria " + UUID.randomUUID();

        var categoria = categoriaService.cadastrar(
                new CategoriaRequestDTO(nome)
        );

        assertNotNull(categoria.id());

        var encontrada = categoriaService.buscarPorId(
                categoria.id()
        );

        assertEquals(nome, encontrada.nome());

        var atualizada = categoriaService.atualizar(
                categoria.id(),
                new CategoriaRequestDTO(nome + " Editada")
        );

        assertEquals(
                nome + " Editada",
                atualizada.nome()
        );

        categoriaService.excluir(categoria.id());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> categoriaService.buscarPorId(
                        categoria.id()
                )
        );
    }

    @Test
    void deveExecutarCrudTecnologia() {

        String nome = "Tecnologia " + UUID.randomUUID();

        var tecnologia = tecnologiaService.cadastrar(
                new TecnologiaRequestDTO(nome)
        );

        assertNotNull(tecnologia.id());

        var encontrada = tecnologiaService.buscarPorId(
                tecnologia.id()
        );

        assertEquals(nome, encontrada.nome());

        var atualizada = tecnologiaService.atualizar(
                tecnologia.id(),
                new TecnologiaRequestDTO(nome + " Editada")
        );

        assertEquals(
                nome + " Editada",
                atualizada.nome()
        );

        tecnologiaService.excluir(tecnologia.id());

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> tecnologiaService.buscarPorId(
                        tecnologia.id()
                )
        );
    }

    @Test
    void deveCadastrarMetaComTecnologias() {

        var meta = metaService.cadastrar(
                1000,
                new MetaRequestDTO(
                        "Meta de teste",
                        1,
                        LocalDate.now().plusDays(30),
                        (short) 3,
                        List.of(1, 2, 2, 3)
                )
        );

        assertNotNull(meta.id());
        assertEquals(3, meta.tecnologias().size());

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(meta.progresso())
        );
    }

    @Test
    void deveAtualizarMetaETecnologias() {

        var meta = metaService.cadastrar(
                1000,
                new MetaRequestDTO(
                        "Meta original",
                        1,
                        LocalDate.now().plusDays(30),
                        (short) 1,
                        List.of(1, 2)
                )
        );

        var atualizada = metaService.atualizar(
                meta.id(),
                1000,
                new MetaRequestDTO(
                        "Meta atualizada",
                        1,
                        LocalDate.now().plusDays(60),
                        (short) 3,
                        List.of(2, 3)
                )
        );

        assertEquals(
                "Meta atualizada",
                atualizada.titulo()
        );

        assertEquals(
                Short.valueOf((short) 3),
                atualizada.prioridade()
        );

        var ids = atualizada.tecnologias()
                .stream()
                .map(TecnologiaResponseDTO::id)
                .toList();

        assertEquals(2, ids.size());
        assertTrue(ids.containsAll(List.of(2, 3)));
        assertFalse(ids.contains(1));
    }

    @Test
    void deveImpedirAcessoAMetaDeOutroUsuario() {

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> metaService.buscarPorId(1, 1010)
        );
    }

    @Test
    void deveImpedirAcessoATarefaDeOutroUsuario() {

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> tarefaService.buscarPorId(1, 1010)
        );
    }

    @Test
    void deveAtualizarProgressoAutomaticamente() {

        var meta = metaService.cadastrar(
                1000,
                new MetaRequestDTO(
                        "Teste de progresso",
                        1,
                        LocalDate.now().plusDays(30),
                        (short) 2,
                        List.of()
                )
        );

        var tarefa1 = tarefaService.cadastrar(
                meta.id(),
                1000,
                new TarefaRequestDTO(
                        "Primeira tarefa",
                        LocalDate.now().plusDays(10),
                        StatusTarefa.PENDENTE,
                        0
                )
        );

        var tarefa2 = tarefaService.cadastrar(
                meta.id(),
                1000,
                new TarefaRequestDTO(
                        "Segunda tarefa",
                        LocalDate.now().plusDays(20),
                        StatusTarefa.PENDENTE,
                        0
                )
        );

        assertNotNull(tarefa1.criadaEm());

        tarefaService.atualizar(
                tarefa1.id(),
                1000,
                new TarefaRequestDTO(
                        "Primeira tarefa",
                        tarefa1.prazo(),
                        StatusTarefa.CONCLUIDA,
                        60
                )
        );

        var metaAtualizada = metaService.buscarPorId(
                meta.id(),
                1000
        );

        assertEquals(
                0,
                new BigDecimal("50.00")
                        .compareTo(metaAtualizada.progresso())
        );

        tarefaService.atualizar(
                tarefa2.id(),
                1000,
                new TarefaRequestDTO(
                        "Segunda tarefa",
                        tarefa2.prazo(),
                        StatusTarefa.CONCLUIDA,
                        30
                )
        );

        metaAtualizada = metaService.buscarPorId(
                meta.id(),
                1000
        );

        assertEquals(
                0,
                new BigDecimal("100.00")
                        .compareTo(metaAtualizada.progresso())
        );

        tarefaService.excluir(tarefa1.id(), 1000);
        tarefaService.excluir(tarefa2.id(), 1000);

        metaAtualizada = metaService.buscarPorId(
                meta.id(),
                1000
        );

        assertEquals(
                0,
                BigDecimal.ZERO.compareTo(
                        metaAtualizada.progresso()
                )
        );
    }
}
