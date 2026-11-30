package com.devtask.service;

import com.devtask.dto.TarefaResponseDTO;
import com.devtask.exception.RecursoNaoEncontradoException;
import com.devtask.exception.RegraNegocioException;
import com.devtask.model.StatusTarefa;
import com.devtask.service.base.ConsultaEstruturadaService;

import com.devtask.structures.queue.Fila;
import com.devtask.structures.search.BuscaBinaria;
import com.devtask.structures.search.BuscaLinear;
import com.devtask.structures.sort.BubbleSort;
import com.devtask.structures.sort.MergeSort;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class TarefaEstruturadaService
        extends ConsultaEstruturadaService<TarefaResponseDTO> {

    private final TarefaService tarefaService;

    public TarefaEstruturadaService(
            TarefaService tarefaService
    ) {
        this.tarefaService = tarefaService;
    }

    @Override
    protected List<TarefaResponseDTO> carregarDados(
            Integer usuarioId
    ) {

        return tarefaService.listarPorUsuario(usuarioId);
    }

    @Override
    protected List<TarefaResponseDTO> ordenarDados(
            List<TarefaResponseDTO> elementos
    ) {

        return BubbleSort.ordenar(
                elementos,
                Comparator.comparing(
                        TarefaResponseDTO::prazo
                ).thenComparing(
                        TarefaResponseDTO::id
                )
        );
    }

    /**
     * Pesquisa tarefas pelo titulo utilizando busca linear.
     */
    public List<TarefaResponseDTO> buscarPorTitulo(
            Integer usuarioId,
            String titulo
    ) {

        if (titulo == null || titulo.isBlank()) {
            throw new RegraNegocioException(
                    "Informe um titulo para realizar a busca."
            );
        }

        String termo = titulo.strip()
                .toLowerCase(Locale.ROOT);

        return BuscaLinear.buscarTodos(
                carregarDados(usuarioId),
                tarefa -> tarefa.titulo()
                        .toLowerCase(Locale.ROOT)
                        .contains(termo)
        );
    }

    /**
     * Ordena as tarefas por ID e executa busca binaria.
     */
    public TarefaResponseDTO buscarPorIdBinario(
            Integer usuarioId,
            Integer tarefaId
    ) {

        if (tarefaId == null || tarefaId <= 0) {
            throw new RegraNegocioException(
                    "O ID da tarefa deve ser positivo."
            );
        }

        List<TarefaResponseDTO> tarefas =
                MergeSort.ordenar(
                        carregarDados(usuarioId),
                        Comparator.comparing(
                                TarefaResponseDTO::id
                        )
                );

        List<Integer> ids = new ArrayList<>(
                tarefas.size()
        );

        for (TarefaResponseDTO tarefa : tarefas) {
            ids.add(tarefa.id());
        }

        int indice = BuscaBinaria.buscarIndice(
                ids,
                tarefaId
        );

        if (indice == -1) {
            throw new RecursoNaoEncontradoException(
                    "Tarefa não encontrada"
            );
        }

        return tarefas.get(indice);
    }

    /**
     * Monta uma fila FIFO com as tarefas nao concluidas.
     *
     * A ordem de entrada considera a data de criacao
     * e o ID como criterio de desempate.
     */
    private Fila<TarefaResponseDTO> montarFila(
            Integer usuarioId
    ) {

        List<TarefaResponseDTO> tarefas =
                MergeSort.ordenar(
                        carregarDados(usuarioId),
                        Comparator.comparing(
                                TarefaResponseDTO::criadaEm
                        ).thenComparing(
                                TarefaResponseDTO::id
                        )
                );

        Fila<TarefaResponseDTO> fila = new Fila<>();

        for (TarefaResponseDTO tarefa : tarefas) {

            if (tarefa.status() != StatusTarefa.CONCLUIDA) {
                fila.enqueue(tarefa);
            }
        }

        return fila;
    }

    /**
     * Retorna todas as tarefas presentes na fila FIFO.
     */
    public List<TarefaResponseDTO> listarFila(
            Integer usuarioId
    ) {

        return montarFila(usuarioId).toList();
    }

    /**
     * Consulta a primeira tarefa sem remove-la.
     */
    public TarefaResponseDTO consultarProxima(
            Integer usuarioId
    ) {

        TarefaResponseDTO tarefa =
                montarFila(usuarioId).peek();

        if (tarefa == null) {
            throw new RecursoNaoEncontradoException(
                    "Não existem tarefas pendentes na fila."
            );
        }

        return tarefa;
    }
}