package com.devtask.structures.search;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.RandomAccess;

/**
 * Implementacao generica e iterativa da busca binaria.
 *
 * A lista deve estar previamente ordenada conforme
 * o comparador utilizado e possuir acesso aleatorio.
 *
 * Complexidade temporal: O(log n).
 * Complexidade espacial auxiliar: O(1).
 */
public final class BuscaBinaria {

    private BuscaBinaria() {
        // Impede a instanciacao da classe utilitaria.
    }

    /**
     * Busca um elemento utilizando sua ordem natural.
     *
     * Retorna -1 quando o elemento nao existe.
     */
    public static <T extends Comparable<? super T>>
    int buscarIndice(List<T> elementos, T alvo) {

        return buscarIndice(
                elementos,
                alvo,
                Comparator.naturalOrder()
        );
    }

    /**
     * Busca um elemento utilizando um comparador.
     *
     * Em caso de duplicatas, retorna o indice de
     * uma das ocorrencias encontradas.
     */
    public static <T> int buscarIndice(
            List<T> elementos,
            T alvo,
            Comparator<? super T> comparador
    ) {

        Objects.requireNonNull(
                elementos,
                "A lista nao pode ser nula."
        );

        Objects.requireNonNull(
                alvo,
                "O alvo nao pode ser nulo."
        );

        Objects.requireNonNull(
                comparador,
                "O comparador nao pode ser nulo."
        );

        if (!(elementos instanceof RandomAccess)) {
            throw new IllegalArgumentException(
                    "A lista deve possuir acesso aleatorio."
            );
        }

        int esquerda = 0;
        int direita = elementos.size() - 1;

        while (esquerda <= direita) {

            int meio = esquerda
                    + (direita - esquerda) / 2;

            T elemento = elementos.get(meio);

            int comparacao = comparador.compare(
                    elemento,
                    alvo
            );

            if (comparacao == 0) {
                return meio;
            }

            if (comparacao < 0) {
                esquerda = meio + 1;
            } else {
                direita = meio - 1;
            }
        }

        return -1;
    }

    /**
     * Retorna o elemento encontrado utilizando
     * sua ordem natural.
     */
    public static <T extends Comparable<? super T>>
    Optional<T> buscar(List<T> elementos, T alvo) {

        return buscar(
                elementos,
                alvo,
                Comparator.naturalOrder()
        );
    }

    /**
     * Retorna o elemento encontrado utilizando
     * um comparador personalizado.
     */
    public static <T> Optional<T> buscar(
            List<T> elementos,
            T alvo,
            Comparator<? super T> comparador
    ) {

        int indice = buscarIndice(
                elementos,
                alvo,
                comparador
        );

        if (indice == -1) {
            return Optional.empty();
        }

        return Optional.of(elementos.get(indice));
    }
}