package com.devtask.structures.queue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implementacao generica de uma fila encadeada FIFO.
 *
 * FIFO: First In, First Out.
 *
 * As operacoes de insercao, remocao e consulta
 * possuem complexidade temporal O(1).
 *
 * Esta estrutura nao e thread-safe.
 *
 * @param <T> tipo dos elementos armazenados
 */
public final class Fila<T> {

    private static final class No<T> {

        private final T elemento;
        private No<T> proximo;

        private No(T elemento) {
            this.elemento = elemento;
            this.proximo = null;
        }
    }

    private No<T> inicio;
    private No<T> fim;
    private int tamanho;

    public Fila() {
        this.inicio = null;
        this.fim = null;
        this.tamanho = 0;
    }

    /**
     * Insere um elemento no final da fila.
     * Complexidade: O(1).
     */
    public void enqueue(T elemento) {

        Objects.requireNonNull(
                elemento,
                "O elemento da fila nao pode ser nulo."
        );

        No<T> novoNo = new No<>(elemento);

        if (isEmpty()) {
            inicio = novoNo;
            fim = novoNo;
        } else {
            fim.proximo = novoNo;
            fim = novoNo;
        }

        tamanho++;
    }

    /**
     * Remove e retorna o primeiro elemento.
     * Retorna null quando a fila esta vazia.
     * Complexidade: O(1).
     */
    public T dequeue() {

        if (isEmpty()) {
            return null;
        }

        T elemento = inicio.elemento;

        inicio = inicio.proximo;
        tamanho--;

        if (inicio == null) {
            fim = null;
        }

        return elemento;
    }

    /**
     * Consulta o primeiro elemento sem remove-lo.
     * Retorna null quando a fila esta vazia.
     * Complexidade: O(1).
     */
    public T peek() {

        if (isEmpty()) {
            return null;
        }

        return inicio.elemento;
    }

    /**
     * Verifica se a fila esta vazia.
     * Complexidade: O(1).
     */
    public boolean isEmpty() {
        return tamanho == 0;
    }

    /**
     * Retorna a quantidade de elementos.
     * Complexidade: O(1).
     */
    public int size() {
        return tamanho;
    }

    /**
     * Remove todos os elementos da fila.
     * Complexidade: O(1).
     */
    public void clear() {
        inicio = null;
        fim = null;
        tamanho = 0;
    }

    /**
     * Retorna uma copia dos elementos em ordem FIFO.
     * Nao modifica a estrutura original.
     * Complexidade temporal: O(n).
     * Complexidade espacial auxiliar: O(n).
     */
    public List<T> toList() {

        List<T> elementos = new ArrayList<>(tamanho);

        No<T> atual = inicio;

        while (atual != null) {
            elementos.add(atual.elemento);
            atual = atual.proximo;
        }

        return List.copyOf(elementos);
    }
}