package com.devtask.structures.search;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BuscaLinearTest {

    @Test
    void deveEncontrarElementoNoInicio() {
        List<String> elementos = List.of("Java", "SQL", "Python");

        assertEquals(0, BuscaLinear.buscarIndice(elementos, "Java"));
    }

    @Test
    void deveEncontrarElementoNoMeio() {
        List<String> elementos = List.of("Java", "SQL", "Python");

        assertEquals(1, BuscaLinear.buscarIndice(elementos, "SQL"));
    }

    @Test
    void deveEncontrarElementoNoFinal() {
        List<String> elementos = List.of("Java", "SQL", "Python");

        assertEquals(2, BuscaLinear.buscarIndice(elementos, "Python"));
    }

    @Test
    void deveRetornarMenosUmQuandoElementoNaoExiste() {
        List<String> elementos = List.of("Java", "SQL", "Python");

        assertEquals(-1, BuscaLinear.buscarIndice(elementos, "HTML"));
    }

    @Test
    void deveBuscarEmListaVazia() {
        List<String> elementos = List.of();

        assertEquals(-1, BuscaLinear.buscarIndice(elementos, "Java"));

        assertTrue(
                BuscaLinear.buscarPrimeiro(
                        elementos, e -> true
                ).isEmpty()
        );

        assertTrue(
                BuscaLinear.buscarTodos(
                        elementos, e -> true
                ).isEmpty()
        );
    }

    @Test
    void deveRetornarPrimeiraOcorrenciaDuplicada() {
        List<String> elementos = List.of("SQL", "Java", "Python", "Java");

        assertEquals(1, BuscaLinear.buscarIndice(elementos, "Java"));
    }

    @Test
    void deveBuscarEmListaNaoOrdenada() {
        List<Integer> numeros = List.of(50, 10, 90, 20, 5);

        assertEquals(3, BuscaLinear.buscarIndice(numeros, 20));
    }

    @Test
    void deveEncontrarPrimeiroElementoPorCriterio() {
        List<Integer> numeros = List.of(10, 25, 40, 60);

        Optional<Integer> resultado = BuscaLinear.buscarPrimeiro(
                numeros,
                numero -> numero > 20
        );

        assertEquals(Optional.of(25), resultado);
    }

    @Test
    void deveRetornarOptionalVazioQuandoNaoEncontrar() {
        List<Integer> numeros = List.of(10, 20, 30);

        Optional<Integer> resultado = BuscaLinear.buscarPrimeiro(
                numeros,
                numero -> numero > 100
        );

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveEncontrarTodosOsElementosPorCriterio() {
        List<Integer> numeros = List.of(10, 15, 20, 25, 30);

        List<Integer> resultado = BuscaLinear.buscarTodos(
                numeros,
                numero -> numero % 2 == 0
        );

        assertEquals(List.of(10, 20, 30), resultado);
    }

    @Test
    void devePreservarOrdemOriginalEDuplicatas() {
        List<Integer> numeros = List.of(30, 10, 30, 20, 5);

        List<Integer> resultado = BuscaLinear.buscarTodos(
                numeros,
                numero -> numero >= 20
        );

        assertEquals(List.of(30, 30, 20), resultado);

        assertEquals(
                List.of(30, 10, 30, 20, 5),
                numeros
        );
    }

    @Test
    void deveRetornarListaImutavel() {
        List<String> elementos = List.of("Java", "SQL");

        List<String> resultado = BuscaLinear.buscarTodos(
                elementos,
                elemento -> true
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> resultado.add("Python")
        );
    }

    @Test
    void deveTratarElementosNulos() {
        List<String> elementos = Arrays.asList(
                null, "Java", null, "SQL"
        );

        assertEquals(0, BuscaLinear.buscarIndice(elementos, null));

        assertEquals(
                Optional.of("Java"),
                BuscaLinear.buscarPrimeiro(
                        elementos,
                        elemento -> elemento.startsWith("J")
                )
        );

        assertEquals(
                List.of("Java", "SQL"),
                BuscaLinear.buscarTodos(
                        elementos,
                        elemento -> true
                )
        );
    }

    @Test
    void deveRejeitarArgumentosInvalidos() {
        assertThrows(
                NullPointerException.class,
                () -> BuscaLinear.buscarIndice(null, "Java")
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaLinear.buscarPrimeiro(null, e -> true)
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaLinear.buscarTodos(null, e -> true)
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaLinear.buscarPrimeiro(List.of("Java"), null)
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaLinear.buscarTodos(List.of("Java"), null)
        );
    }

    @Test
    void deveBuscarTarefasPorTitulo() {
        record TarefaTeste(Integer id, String titulo) {}

        List<TarefaTeste> tarefas = List.of(
                new TarefaTeste(1, "Estudar Java"),
                new TarefaTeste(2, "Revisar SQL"),
                new TarefaTeste(3, "Praticar JAVA POO")
        );

        List<TarefaTeste> resultado = BuscaLinear.buscarTodos(
                tarefas,
                tarefa -> tarefa.titulo()
                        .toLowerCase(Locale.ROOT)
                        .contains("java")
        );

        assertEquals(
                List.of(tarefas.get(0), tarefas.get(2)),
                resultado
        );
    }
}