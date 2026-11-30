package com.devtask.structures.search;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BuscaBinariaTest {

    @Test
    void deveEncontrarElementoNoInicio() {
        List<Integer> numeros = List.of(10, 20, 30, 40, 50);

        assertEquals(0, BuscaBinaria.buscarIndice(numeros, 10));
    }

    @Test
    void deveEncontrarElementoNoMeio() {
        List<Integer> numeros = List.of(10, 20, 30, 40, 50);

        assertEquals(2, BuscaBinaria.buscarIndice(numeros, 30));
    }

    @Test
    void deveEncontrarElementoNoFinal() {
        List<Integer> numeros = List.of(10, 20, 30, 40, 50);

        assertEquals(4, BuscaBinaria.buscarIndice(numeros, 50));
    }

    @Test
    void deveRetornarMenosUmQuandoElementoNaoExiste() {
        List<Integer> numeros = List.of(10, 20, 30, 40, 50);

        assertEquals(-1, BuscaBinaria.buscarIndice(numeros, 35));
        assertEquals(-1, BuscaBinaria.buscarIndice(numeros, 5));
        assertEquals(-1, BuscaBinaria.buscarIndice(numeros, 60));
    }

    @Test
    void deveBuscarEmListaVazia() {
        List<Integer> numeros = List.of();

        assertEquals(-1, BuscaBinaria.buscarIndice(numeros, 10));
        assertTrue(BuscaBinaria.buscar(numeros, 10).isEmpty());
    }

    @Test
    void deveBuscarEmListaComUmElemento() {
        List<Integer> numeros = List.of(10);

        assertEquals(0, BuscaBinaria.buscarIndice(numeros, 10));
        assertEquals(-1, BuscaBinaria.buscarIndice(numeros, 20));
    }

    @Test
    void deveEncontrarElementoDuplicado() {
        List<Integer> numeros = List.of(10, 20, 20, 20, 30);

        int indice = BuscaBinaria.buscarIndice(numeros, 20);

        assertTrue(indice >= 1 && indice <= 3);
        assertEquals(20, numeros.get(indice));
    }

    @Test
    void deveRetornarElementoEncontrado() {
        List<Integer> numeros = List.of(10, 20, 30);

        assertEquals(
                Optional.of(20),
                BuscaBinaria.buscar(numeros, 20)
        );
    }

    @Test
    void deveRetornarOptionalVazioQuandoNaoEncontrar() {
        List<Integer> numeros = List.of(10, 20, 30);

        assertTrue(BuscaBinaria.buscar(numeros, 40).isEmpty());
    }

    @Test
    void deveBuscarStringsEmOrdemNatural() {
        List<String> tecnologias = List.of(
                "HTML", "Java", "Python", "SQL"
        );

        assertEquals(
                1,
                BuscaBinaria.buscarIndice(tecnologias, "Java")
        );
    }

    @Test
    void deveBuscarEmOrdemDecrescente() {
        List<Integer> numeros = List.of(50, 40, 30, 20, 10);

        assertEquals(
                3,
                BuscaBinaria.buscarIndice(
                        numeros,
                        20,
                        Comparator.reverseOrder()
                )
        );
    }

    @Test
    void deveBuscarTarefaPorId() {
        record TarefaTeste(Integer id, String titulo) {}

        List<TarefaTeste> tarefas = List.of(
                new TarefaTeste(1, "Estudar Java"),
                new TarefaTeste(2, "Revisar SQL"),
                new TarefaTeste(3, "Praticar POO")
        );

        Comparator<TarefaTeste> comparador =
                Comparator.comparing(TarefaTeste::id);

        Optional<TarefaTeste> resultado = BuscaBinaria.buscar(
                tarefas,
                new TarefaTeste(2, ""),
                comparador
        );

        assertEquals(
                Optional.of(tarefas.get(1)),
                resultado
        );
    }

    @Test
    void naoDeveModificarListaOriginal() {
        List<Integer> numeros = new ArrayList<>(
                List.of(10, 20, 30, 40, 50)
        );

        List<Integer> copia = List.copyOf(numeros);

        BuscaBinaria.buscarIndice(numeros, 30);

        assertEquals(copia, numeros);
    }

    @Test
    void deveRejeitarArgumentosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> BuscaBinaria.buscarIndice(null, 10)
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaBinaria.buscarIndice(
                        List.of(10, 20), null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> BuscaBinaria.buscarIndice(
                        List.of(10, 20), 10, null
                )
        );
    }

    @Test
    void deveRejeitarListaSemAcessoAleatorio() {
        List<Integer> numeros = new LinkedList<>(
                List.of(10, 20, 30)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> BuscaBinaria.buscarIndice(numeros, 20)
        );
    }

    @Test
    void deveRealizarQuantidadeLogaritmicaDeComparacoes() {
        List<Integer> numeros = new ArrayList<>();

        for (int i = 0; i < 1024; i++) {
            numeros.add(i);
        }

        AtomicInteger comparacoes = new AtomicInteger();

        Comparator<Integer> comparador = (a, b) -> {
            comparacoes.incrementAndGet();
            return Integer.compare(a, b);
        };

        int indice = BuscaBinaria.buscarIndice(
                numeros,
                1023,
                comparador
        );

        assertEquals(1023, indice);
        assertTrue(comparacoes.get() > 0);

        assertTrue(
                comparacoes.get() <= 11,
                "A busca excedeu o limite esperado de comparacoes."
        );
    }
}