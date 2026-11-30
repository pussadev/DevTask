package com.devtask.service;

import com.devtask.dto.MetaResponseDTO;
import com.devtask.service.base.ConsultaEstruturadaService;
import com.devtask.structures.sort.MergeSort;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class MetaEstruturadaService
        extends ConsultaEstruturadaService<MetaResponseDTO> {

    private final MetaService metaService;

    public MetaEstruturadaService(
            MetaService metaService
    ) {
        this.metaService = metaService;
    }

    @Override
    protected List<MetaResponseDTO> carregarDados(
            Integer usuarioId
    ) {

        return metaService.listar(usuarioId);
    }

    @Override
    protected List<MetaResponseDTO> ordenarDados(
            List<MetaResponseDTO> elementos
    ) {

        return MergeSort.ordenar(
                elementos,
                Comparator.comparing(
                        MetaResponseDTO::prioridade
                ).reversed()
                .thenComparing(
                        MetaResponseDTO::prazo
                )
                .thenComparing(
                        MetaResponseDTO::id
                )
        );
    }
}