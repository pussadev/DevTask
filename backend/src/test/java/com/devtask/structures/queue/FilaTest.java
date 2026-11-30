package com.devtask.structures.queue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FilaTest {

    private Fila<String> fila;

    @BeforeEach
    void configurar() {
        fila = new Fila<>();
    }

    @Test
    void deveInicializarFilaVazia() {
        assertTrue(fila.isEmpty());
        assertEquals(0, fila.size());
    }

    @Test
    void deveInserirElementoNaFila() {
        fila.enqueue("Estudar Java");

        assertFalse(fila.isEmpty());
        assertEquals(1, fila.size());
        assertEquals("Estudar Java", fila.peek());
    }

    @Test
    void deveRespeitarOrdemFIFO() {
        fila.enqueue("Java");
        fila.enqueue("SQL");
        fila.enqueue("Spring Boot");

        assertEquals("Java", fila.dequeue());
        assertEquals("SQL", fila.dequeue());
        assertEquals("Spring Boot", fila.dequeue());

        assertTrue(fila.isEmpty());
        assertEquals(0, fila.size());
    }

    @Test
    void deveConsultarPrimeiroElementoSemRemover() {
        fila.enqueue("Java");
        fila.enqueue("SQL");

        assertEquals("Java", fila.peek());
        assertEquals("Java", fila.peek());
        assertEquals(2, fila.size());
    }

    @Test
    void deveRetornarNullAoRemoverDeFilaVazia() {
        assertNull(fila.dequeue());
        assertTrue(fila.isEmpty());
        assertEquals(0, fila.size());
    }

    @Test
    void deveRetornarNullAoConsultarFilaVazia() {
        assertNull(fila.peek());
    }

    @Test
    void deveAtualizarTamanhoCorretamente() {
        fila.enqueue("Java");
        fila.enqueue("SQL");
        fila.enqueue("Spring Boot");

        assertEquals(3, fila.size());

        fila.dequeue();

        assertEquals(2, fila.size());

        fila.dequeue();

        assertEquals(1, fila.size());

        fila.dequeue();

        assertEquals(0, fila.size());
        assertTrue(fila.isEmpty());
    }

    @Test
    void devePermitirReutilizacaoAposEsvaziar() {
        fila.enqueue("Java");
        fila.dequeue();

        fila.enqueue("SQL");

        assertEquals("SQL", fila.peek());
        assertEquals("SQL", fila.dequeue());
        assertTrue(fila.isEmpty());
    }

    @Test
    void deveRejeitarElementoNulo() {
        fila.enqueue("Java");

        assertThrows(
                NullPointerException.class,
                () -> fila.enqueue(null)
        );

        assertEquals(1, fila.size());
        assertEquals("Java", fila.peek());
    }

    @Test
    void deveLimparTodosOsElementos() {
        fila.enqueue("Java");
        fila.enqueue("SQL");

        fila.clear();

        assertTrue(fila.isEmpty());
        assertEquals(0, fila.size());
        assertNull(fila.peek());
        assertNull(fila.dequeue());

        fila.enqueue("Spring Boot");

        assertEquals("Spring Boot", fila.dequeue());
        assertTrue(fila.isEmpty());
    }

    @Test
    void deveRetornarCopiaImutavelEmOrdemFIFO() {
        fila.enqueue("Java");
        fila.enqueue("SQL");
        fila.enqueue("Spring Boot");

        List<String> elementos = fila.toList();

        assertEquals(
                List.of("Java", "SQL", "Spring Boot"),
                elementos
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> elementos.add("Python")
        );

        fila.dequeue();

        assertEquals(3, elementos.size());
        assertEquals(2, fila.size());
    }

    @Test
    void deveFuncionarComDiferentesTipos() {
        Fila<Integer> filaNumerica = new Fila<>();

        filaNumerica.enqueue(10);
        filaNumerica.enqueue(20);
        filaNumerica.enqueue(30);

        assertEquals(10, filaNumerica.dequeue());
        assertEquals(20, filaNumerica.dequeue());
        assertEquals(30, filaNumerica.dequeue());

        assertTrue(filaNumerica.isEmpty());
    }
}