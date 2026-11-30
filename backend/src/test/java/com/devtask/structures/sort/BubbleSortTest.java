package com.devtask.structures.sort;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BubbleSortTest {

    @Test
    void deveOrdenarNumerosEmOrdemCrescente() {
        assertEquals(
                List.of(1, 3, 4, 5, 8),
                BubbleSort.ordenar(List.of(5, 3, 8, 1, 4))
        );
    }

    @Test
    void deveOrdenarNumerosEmOrdemDecrescente() {
        assertEquals(
                List.of(8, 5, 4, 3, 1),
                BubbleSort.ordenar(
                        List.of(5, 3, 8, 1, 4),
                        Comparator.reverseOrder()
                )
        );
    }

    @Test
    void deveOrdenarListaVazia() {
        List<Integer> numeros = List.of();

        assertTrue(BubbleSort.ordenar(numeros).isEmpty());
    }

    @Test
    void deveOrdenarListaComUmElemento() {
        assertEquals(
                List.of(10),
                BubbleSort.ordenar(List.of(10))
        );
    }

    @Test
    void deveOrdenarListaInvertida() {
        assertEquals(
                List.of(1, 2, 3, 4, 5),
                BubbleSort.ordenar(List.of(5, 4, 3, 2, 1))
        );
    }

    @Test
    void devePreservarElementosDuplicados() {
        assertEquals(
                List.of(1, 2, 2, 3, 3, 5),
                BubbleSort.ordenar(List.of(3, 2, 5, 2, 1, 3))
        );
    }

    @Test
    void deveOrdenarNumerosNegativos() {
        assertEquals(
                List.of(-10, -5, 0, 3, 8),
                BubbleSort.ordenar(List.of(3, -5, 8, 0, -10))
        );
    }

    @Test
    void deveOrdenarStrings() {
        assertEquals(
                List.of("HTML", "Java", "Python", "SQL"),
                BubbleSort.ordenar(
                        List.of("SQL", "Java", "HTML", "Python")
                )
        );
    }

    @Test
    void naoDeveModificarListaOriginal() {
        List<Integer> original = new ArrayList<>(
                List.of(5, 3, 1)
        );

        List<Integer> resultado = BubbleSort.ordenar(original);

        assertEquals(List.of(5, 3, 1), original);
        assertEquals(List.of(1, 3, 5), resultado);
    }

    @Test
    void deveRetornarListaImutavel() {
        List<Integer> resultado =
                BubbleSort.ordenar(List.of(3, 2, 1));

        assertThrows(
                UnsupportedOperationException.class,
                () -> resultado.add(4)
        );
    }

    @Test
    void deveOrdenarLinkedList() {
        List<Integer> numeros = new LinkedList<>(
                List.of(5, 1, 3, 2)
        );

        assertEquals(
                List.of(1, 2, 3, 5),
                BubbleSort.ordenar(numeros)
        );
    }

    @Test
    void deveRejeitarArgumentosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> BubbleSort.<Integer>ordenar(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> BubbleSort.ordenar(
                        List.of(1, 2, 3), null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> BubbleSort.ordenar(
                        Arrays.asList(1, null, 3)
                )
        );
    }

    @Test
    void deveOrdenarTarefasPorPrazo() {
        record TarefaTeste(
                Integer id,
                String titulo,
                LocalDate prazo
        ) {}

        TarefaTeste tarefa1 = new TarefaTeste(
                1, "Estudar Java",
                LocalDate.of(2027, 1, 15)
        );

        TarefaTeste tarefa2 = new TarefaTeste(
                2, "Revisar SQL",
                LocalDate.of(2027, 1, 5)
        );

        TarefaTeste tarefa3 = new TarefaTeste(
                3, "Praticar POO",
                LocalDate.of(2027, 1, 10)
        );

        List<TarefaTeste> resultado = BubbleSort.ordenar(
                List.of(tarefa1, tarefa2, tarefa3),
                Comparator.comparing(TarefaTeste::prazo)
        );

        assertEquals(
                List.of(tarefa2, tarefa3, tarefa1),
                resultado
        );
    }

    @Test
    void devePreservarEstabilidade() {
        record Item(String nome, Integer prioridade) {}

        Item a = new Item("A", 2);
        Item b = new Item("B", 1);
        Item c = new Item("C", 2);
        Item d = new Item("D", 1);

        List<Item> resultado = BubbleSort.ordenar(
                List.of(a, b, c, d),
                Comparator.comparing(Item::prioridade)
        );

        assertEquals(
                List.of(b, d, a, c),
                resultado
        );
    }

    @Test
    void deveEncerrarAntecipadamenteQuandoListaOrdenada() {
        List<Integer> numeros = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            numeros.add(i);
        }

        AtomicInteger comparacoes = new AtomicInteger();

        Comparator<Integer> comparador = (a, b) -> {
            comparacoes.incrementAndGet();
            return Integer.compare(a, b);
        };

        assertEquals(
                numeros,
                BubbleSort.ordenar(numeros, comparador)
        );

        assertEquals(99, comparacoes.get());
    }

    @Test
    void deveRespeitarQuantidadeDeComparacoesNoPiorCaso() {
        List<Integer> numeros = new ArrayList<>();

        for (int i = 100; i >= 1; i--) {
            numeros.add(i);
        }

        AtomicInteger comparacoes = new AtomicInteger();

        Comparator<Integer> comparador = (a, b) -> {
            comparacoes.incrementAndGet();
            return Integer.compare(a, b);
        };

        List<Integer> resultado =
                BubbleSort.ordenar(numeros, comparador);

        assertEquals(1, resultado.get(0));
        assertEquals(100, resultado.get(99));
        assertEquals(4950, comparacoes.get());
    }
}