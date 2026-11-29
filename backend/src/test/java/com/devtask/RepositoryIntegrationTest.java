
package com.devtask;

import com.devtask.model.StatusTarefa;
import com.devtask.repository.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional(readOnly = true)
class RepositoryIntegrationTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TecnologiaRepository tecnologiaRepository;

    @Autowired
    private MetaRepository metaRepository;

    @Autowired
    private TarefaRepository tarefaRepository;

    @Autowired
    private MetaTecnologiaRepository metaTecnologiaRepository;

    @Test
    void deveConsultarUsuario() {
        assertTrue(usuarioRepository
                .findByEmail("ana@example.test").isPresent());

        assertTrue(usuarioRepository
                .existsByEmail("ana@example.test"));

        System.out.println("UsuarioRepository: APROVADO");
    }

    @Test
    void deveConsultarCategorias() {
        assertTrue(categoriaRepository
                .findByNome("Backend").isPresent());

        assertTrue(categoriaRepository
                .existsByNome("Backend"));

        assertFalse(categoriaRepository
                .findAllByOrderByNomeAsc().isEmpty());

        System.out.println("CategoriaRepository: APROVADO");
    }

    @Test
    void deveConsultarTecnologias() {
        assertTrue(tecnologiaRepository
                .findByNome("Java").isPresent());

        assertTrue(tecnologiaRepository
                .existsByNome("Java"));

        assertFalse(tecnologiaRepository
                .findAllByOrderByNomeAsc().isEmpty());

        System.out.println("TecnologiaRepository: APROVADO");
    }

    @Test
    void deveConsultarMetas() {
        assertFalse(metaRepository
                .findByUsuarioId(1000).isEmpty());

        assertTrue(metaRepository
                .findByIdAndUsuarioId(1, 1000).isPresent());

        assertTrue(metaRepository
                .findByIdAndUsuarioId(1, 1010).isEmpty());

        assertEquals(1L,
                metaRepository.countByUsuarioId(1000));

        System.out.println("MetaRepository: APROVADO");
    }

    @Test
    void deveConsultarTarefas() {
        assertEquals(2,
                tarefaRepository.findByMetaId(1).size());

        assertEquals(1L,
                tarefaRepository.countByMetaIdAndStatus(
                        1, StatusTarefa.CONCLUIDA));

        assertFalse(tarefaRepository
                .findByMetaUsuarioId(1000).isEmpty());

        assertTrue(tarefaRepository
                .findByIdAndMetaUsuarioId(1, 1010).isEmpty());

        System.out.println("TarefaRepository: APROVADO");
    }

    @Test
    void deveConsultarAssociacoes() {
        assertEquals(3,
                metaTecnologiaRepository
                        .findByMetaId(1).size());

        assertTrue(metaTecnologiaRepository
                .existsByMetaIdAndTecnologiaId(1, 1));

        assertEquals(3L,
                metaTecnologiaRepository.countByMetaId(1));

        System.out.println("MetaTecnologiaRepository: APROVADO");
    }
}
