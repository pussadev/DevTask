package com.devtask.structures.sort;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MergeSortTest {

    @Test
    void deveOrdenarEmOrdemCrescente() {
        assertEquals(
                List.of(1, 2, 3, 4, 5),
                MergeSort.ordenar(List.of(5, 3, 1, 4, 2))
        );
    }

    @Test
    void deveOrdenarEmOrdemDecrescente() {
        assertEquals(
                List.of(5, 4, 3, 2, 1),
                MergeSort.ordenar(
                        List.of(3, 1, 5, 2, 4),
                        Comparator.reverseOrder()
                )
        );
    }

    @Test
    void deveOrdenarListaVazia() {
        List<Integer> numeros = List.of();

        assertTrue(MergeSort.ordenar(numeros).isEmpty());
    }

    @Test
    void deveOrdenarListaComUmElemento() {
        assertEquals(
                List.of(10),
                MergeSort.ordenar(List.of(10))
        );
    }

    @Test
    void deveOrdenarListaJaOrdenada() {
        List<Integer> numeros = List.of(1, 2, 3, 4, 5);

        assertEquals(
                numeros,
                MergeSort.ordenar(numeros)
        );
    }

    @Test
    void deveOrdenarListaInvertida() {
        assertEquals(
                List.of(1, 2, 3, 4, 5),
                MergeSort.ordenar(List.of(5, 4, 3, 2, 1))
        );
    }

    @Test
    void devePreservarDuplicatas() {
        assertEquals(
                List.of(1, 2, 2, 3, 3, 5),
                MergeSort.ordenar(List.of(3, 2, 5, 2, 1, 3))
        );
    }

    @Test
    void deveOrdenarNumerosNegativos() {
        assertEquals(
                List.of(-10, -5, 0, 3, 8),
                MergeSort.ordenar(List.of(3, -5, 8, 0, -10))
        );
    }

    @Test
    void deveOrdenarStrings() {
        assertEquals(
                List.of("HTML", "Java", "Python", "SQL"),
                MergeSort.ordenar(
                        List.of("SQL", "Java", "HTML", "Python")
                )
        );
    }

    @Test
    void naoDeveModificarListaOriginal() {
        List<Integer> original = new ArrayList<>(
                List.of(5, 3, 1)
        );

        List<Integer> resultado = MergeSort.ordenar(original);

        assertEquals(List.of(5, 3, 1), original);
        assertEquals(List.of(1, 3, 5), resultado);
    }

    @Test
    void deveRetornarListaImutavel() {
        List<Integer> resultado =
                MergeSort.ordenar(List.of(3, 2, 1));

        assertThrows(
                UnsupportedOperationException.class,
                () -> resultado.add(4)
        );
    }

    @Test
    void deveOrdenarLinkedList() {
        List<Integer> numeros = new LinkedList<>(
                List.of(4, 2, 1, 3)
        );

        assertEquals(
                List.of(1, 2, 3, 4),
                MergeSort.ordenar(numeros)
        );
    }

    @Test
    void deveRejeitarArgumentosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> MergeSort.<Integer>ordenar(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> MergeSort.ordenar(
                        List.of(1, 2), null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> MergeSort.ordenar(
                        Arrays.asList(1, null, 3)
                )
        );
    }

    @Test
    void deveOrdenarMetasPorPrioridade() {
        record MetaTeste(
                Integer id,
                String titulo,
                Integer prioridade
        ) {}

        MetaTeste a = new MetaTeste(1, "Java", 1);
        MetaTeste b = new MetaTeste(2, "SQL", 3);
        MetaTeste c = new MetaTeste(3, "Spring Boot", 2);

        List<MetaTeste> resultado = MergeSort.ordenar(
                List.of(a, b, c),
                Comparator.comparing(
                        MetaTeste::prioridade
                ).reversed()
        );

        assertEquals(List.of(b, c, a), resultado);
    }

    @Test
    void devePreservarEstabilidade() {
        record Item(String nome, Integer prioridade) {}

        Item a = new Item("A", 2);
        Item b = new Item("B", 1);
        Item c = new Item("C", 2);
        Item d = new Item("D", 1);

        List<Item> resultado = MergeSort.ordenar(
                List.of(a, b, c, d),
                Comparator.comparing(Item::prioridade)
        );

        assertEquals(List.of(b, d, a, c), resultado);
    }

    @Test
    void deveRespeitarLimiteDeComparacoes() {
        List<Integer> numeros = new ArrayList<>();

        for (int i = 1023; i >= 0; i--) {
            numeros.add(i);
        }

        AtomicInteger comparacoes = new AtomicInteger();

        Comparator<Integer> comparador = (a, b) -> {
            comparacoes.incrementAndGet();
            return Integer.compare(a, b);
        };

        List<Integer> resultado =
                MergeSort.ordenar(numeros, comparador);

        for (int i = 0; i < 1024; i++) {
            assertEquals(i, resultado.get(i));
        }

        assertTrue(comparacoes.get() > 0);
        assertTrue(comparacoes.get() <= 10240);
    }

    @Test
    void deveOrdenarGrandeListaAleatoria() {
        Random random = new Random(42);

        List<Integer> numeros = new ArrayList<>();

        for (int i = 0; i < 10000; i++) {
            numeros.add(random.nextInt(100000));
        }

        List<Integer> esperado = new ArrayList<>(numeros);

        esperado.sort(Comparator.naturalOrder());

        assertEquals(
                esperado,
                MergeSort.ordenar(numeros)
        );
    }
}