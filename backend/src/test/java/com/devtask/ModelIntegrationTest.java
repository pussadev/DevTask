
package com.devtask;

import com.devtask.model.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@Transactional(readOnly = true)
class ModelIntegrationTest {

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void deveConsultarUsuarios() {
        var usuarios = entityManager
                .createQuery("SELECT u FROM Usuario u", Usuario.class)
                .getResultList();

        assertFalse(usuarios.isEmpty());
        System.out.println("Usuarios encontrados: " + usuarios.size());
    }

    @Test
    void deveConsultarCategorias() {
        var categorias = entityManager
                .createQuery("SELECT c FROM Categoria c", Categoria.class)
                .getResultList();

        assertFalse(categorias.isEmpty());
        System.out.println("Categorias encontradas: " + categorias.size());
    }

    @Test
    void deveConsultarTecnologias() {
        var tecnologias = entityManager
                .createQuery("SELECT t FROM Tecnologia t", Tecnologia.class)
                .getResultList();

        assertFalse(tecnologias.isEmpty());
        System.out.println("Tecnologias encontradas: " + tecnologias.size());
    }

    @Test
    void deveConsultarMetas() {
        var metas = entityManager
                .createQuery("SELECT m FROM Meta m", Meta.class)
                .getResultList();

        assertFalse(metas.isEmpty());
        System.out.println("Metas encontradas: " + metas.size());
    }

    @Test
    void deveConsultarTarefas() {
        var tarefas = entityManager
                .createQuery("SELECT t FROM Tarefa t", Tarefa.class)
                .getResultList();

        assertFalse(tarefas.isEmpty());
        System.out.println("Tarefas encontradas: " + tarefas.size());
    }

    @Test
    void deveConsultarMetaTecnologias() {
        var associacoes = entityManager
                .createQuery(
                    "SELECT mt FROM MetaTecnologia mt",
                    MetaTecnologia.class
                )
                .getResultList();

        assertFalse(associacoes.isEmpty());
        System.out.println("Associacoes encontradas: " + associacoes.size());
    }
}
