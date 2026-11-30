package com.devtask.structures.search;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Implementacao generica do algoritmo de busca linear.
 *
 * Percorre os elementos sequencialmente, sem exigir
 * que a colecao esteja previamente ordenada.
 */
public final class BuscaLinear {

    private BuscaLinear() {
        // Impede a instanciacao da classe utilitaria.
    }

    /**
     * Retorna o indice da primeira ocorrencia encontrada.
     *
     * Retorna -1 quando o elemento nao existe.
     *
     * Complexidade temporal: O(n).
     * Complexidade espacial auxiliar: O(1).
     */
    public static <T> int buscarIndice(
            List<T> elementos,
            T alvo
    ) {

        Objects.requireNonNull(
                elementos,
                "A lista nao pode ser nula."
        );

        int indice = 0;

        for (T elemento : elementos) {

            if (Objects.equals(elemento, alvo)) {
                return indice;
            }

            indice++;
        }

        return -1;
    }

    /**
     * Retorna o primeiro elemento que atende ao criterio.
     *
     * Complexidade temporal: O(n).
     * Complexidade espacial auxiliar: O(1).
     */
    public static <T> Optional<T> buscarPrimeiro(
            List<T> elementos,
            Predicate<? super T> criterio
    ) {

        Objects.requireNonNull(
                elementos,
                "A lista nao pode ser nula."
        );

        Objects.requireNonNull(
                criterio,
                "O criterio nao pode ser nulo."
        );

        for (T elemento : elementos) {

            if (elemento != null && criterio.test(elemento)) {
                return Optional.of(elemento);
            }
        }

        return Optional.empty();
    }

    /**
     * Retorna todos os elementos que atendem ao criterio.
     *
     * Preserva a ordem original dos elementos.
     *
     * Complexidade temporal: O(n).
     * Complexidade espacial auxiliar: O(k),
     * sendo k a quantidade de resultados encontrados.
     */
    public static <T> List<T> buscarTodos(
            List<T> elementos,
            Predicate<? super T> criterio
    ) {

        Objects.requireNonNull(
                elementos,
                "A lista nao pode ser nula."
        );

        Objects.requireNonNull(
                criterio,
                "O criterio nao pode ser nulo."
        );

        List<T> resultados = new ArrayList<>();

        for (T elemento : elementos) {

            if (elemento != null && criterio.test(elemento)) {
                resultados.add(elemento);
            }
        }

        return List.copyOf(resultados);
    }
}