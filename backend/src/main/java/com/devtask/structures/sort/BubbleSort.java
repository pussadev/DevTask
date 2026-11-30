package com.devtask.structures.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Implementacao generica do algoritmo Bubble Sort.
 *
 * Utiliza comparacoes entre elementos adjacentes
 * e encerra antecipadamente quando nao existem trocas.
 *
 * Melhor caso: O(n).
 * Caso medio: O(n²).
 * Pior caso: O(n²).
 * Espaco adicional: O(n).
 *
 * A lista original nao e modificada.
 * O algoritmo preserva a ordem dos elementos equivalentes.
 */
public final class BubbleSort {

    private BubbleSort() {
        // Impede a instanciacao da classe utilitaria.
    }

    /**
     * Ordena os elementos utilizando sua ordem natural.
     */
    public static <T extends Comparable<? super T>>
    List<T> ordenar(List<T> elementos) {

        return ordenar(
                elementos,
                Comparator.naturalOrder()
        );
    }

    /**
     * Ordena os elementos utilizando um comparador.
     *
     * Retorna uma nova lista imutavel.
     */
    public static <T> List<T> ordenar(
            List<T> elementos,
            Comparator<? super T> comparador
    ) {

        Objects.requireNonNull(
                elementos,
                "A lista nao pode ser nula."
        );

        Objects.requireNonNull(
                comparador,
                "O comparador nao pode ser nulo."
        );

        List<T> copia = new ArrayList<>(elementos);

        for (T elemento : copia) {
            Objects.requireNonNull(
                    elemento,
                    "Os elementos nao podem ser nulos."
            );
        }

        int tamanho = copia.size();

        for (int i = 0; i < tamanho - 1; i++) {

            boolean houveTroca = false;

            for (int j = 0; j < tamanho - 1 - i; j++) {

                T atual = copia.get(j);
                T proximo = copia.get(j + 1);

                if (comparador.compare(atual, proximo) > 0) {

                    copia.set(j, proximo);
                    copia.set(j + 1, atual);

                    houveTroca = true;
                }
            }

            if (!houveTroca) {
                break;
            }
        }

        return List.copyOf(copia);
    }
}