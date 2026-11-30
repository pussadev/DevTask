package com.devtask.structures.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Implementacao generica e estavel do Merge Sort.
 *
 * Estrategia: divisao e conquista.
 * Complexidade temporal: O(n log n).
 * Espaco adicional: O(n).
 * Pilha de recursao: O(log n).
 *
 * A lista original nao e modificada.
 */
public final class MergeSort {

    private MergeSort() {
    }

    public static <T extends Comparable<? super T>>
    List<T> ordenar(List<T> elementos) {

        return ordenar(
                elementos,
                Comparator.naturalOrder()
        );
    }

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

        List<T> auxiliar = new ArrayList<>(copia);

        dividir(
                copia,
                auxiliar,
                0,
                copia.size() - 1,
                comparador
        );

        return List.copyOf(copia);
    }

    private static <T> void dividir(
            List<T> elementos,
            List<T> auxiliar,
            int inicio,
            int fim,
            Comparator<? super T> comparador
    ) {

        if (inicio >= fim) {
            return;
        }

        int meio = inicio + (fim - inicio) / 2;

        dividir(
                elementos, auxiliar,
                inicio, meio, comparador
        );

        dividir(
                elementos, auxiliar,
                meio + 1, fim, comparador
        );

        intercalar(
                elementos, auxiliar,
                inicio, meio, fim, comparador
        );
    }

    private static <T> void intercalar(
            List<T> elementos,
            List<T> auxiliar,
            int inicio,
            int meio,
            int fim,
            Comparator<? super T> comparador
    ) {

        for (int i = inicio; i <= fim; i++) {
            auxiliar.set(i, elementos.get(i));
        }

        int esquerda = inicio;
        int direita = meio + 1;
        int atual = inicio;

        while (esquerda <= meio && direita <= fim) {

            if (comparador.compare(
                    auxiliar.get(esquerda),
                    auxiliar.get(direita)
            ) <= 0) {

                elementos.set(
                        atual++,
                        auxiliar.get(esquerda++)
                );

            } else {

                elementos.set(
                        atual++,
                        auxiliar.get(direita++)
                );
            }
        }

        while (esquerda <= meio) {
            elementos.set(
                    atual++,
                    auxiliar.get(esquerda++)
            );
        }

        while (direita <= fim) {
            elementos.set(
                    atual++,
                    auxiliar.get(direita++)
            );
        }
    }
}