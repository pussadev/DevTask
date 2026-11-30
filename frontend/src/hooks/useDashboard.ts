
import { useQuery } from '@tanstack/react-query'
import { metaService } from '../services/meta.service'
import { tarefaService } from '../services/tarefa.service'
import { useAuth } from './useAuth'

export function useDashboard() {
  const { usuario } = useAuth()

  const metasQuery = useQuery({
    queryKey: ['metas', usuario?.id],
    queryFn: () => metaService.listar(),
    enabled: Boolean(usuario),
  })

  const tarefasQuery = useQuery({
    queryKey: ['tarefas', usuario?.id],
    queryFn: () => tarefaService.listar(),
    enabled: Boolean(usuario),
  })

  const metas = metasQuery.data ?? []
  const tarefas = tarefasQuery.data ?? []

  const concluidas = tarefas.filter(
    (tarefa) => tarefa.status === 'CONCLUIDA',
  ).length

  const emAndamento = tarefas.filter(
    (tarefa) => tarefa.status === 'EM_ANDAMENTO',
  ).length

  const pendentes = tarefas.filter(
    (tarefa) => tarefa.status === 'PENDENTE',
  ).length

  const minutos = tarefas.reduce(
    (total, tarefa) => total + tarefa.minutos,
    0,
  )

  const progressoGeral = tarefas.length
    ? Math.round((concluidas / tarefas.length) * 100)
    : 0

  return {
    metas,
    tarefas,

    indicadores: {
      totalMetas: metas.length,
      totalTarefas: tarefas.length,
      concluidas,
      emAndamento,
      pendentes,
      minutos,
      progressoGeral,
    },

    carregando:
      metasQuery.isPending || tarefasQuery.isPending,

    atualizando:
      metasQuery.isFetching || tarefasQuery.isFetching,

    erro:
      metasQuery.error ?? tarefasQuery.error,

    atualizar: async () => {
      await Promise.all([
        metasQuery.refetch(),
        tarefasQuery.refetch(),
      ])
    },
  }
}
