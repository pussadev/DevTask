import {
  Target,
  ListTodo,
  CheckCircle2,
  Clock,
  RefreshCw,
  AlertCircle,
} from 'lucide-react'

import {
  PieChart,
  Pie,
  Cell,
  ResponsiveContainer,
  Tooltip,
} from 'recharts'

import { useAuth } from '../../hooks/useAuth'
import { useDashboard } from '../../hooks/useDashboard'
import { StatCard } from '../../components/ui/StatCard'
import { Button } from '../../components/ui/Button'
import { getApiError } from '../../lib/api-error'

export function DashboardPage() {
  const { usuario } = useAuth()

  const {
    metas,
    indicadores,
    carregando,
    atualizando,
    erro,
    atualizar,
  } = useDashboard()

  const dadosGrafico = [
    {
      nome: 'Concluídas',
      valor: indicadores.concluidas,
      cor: '#22c55e',
    },
    {
      nome: 'Em andamento',
      valor: indicadores.emAndamento,
      cor: '#3b82f6',
    },
    {
      nome: 'Pendentes',
      valor: indicadores.pendentes,
      cor: '#f59e0b',
    },
  ]

  const horas = Math.floor(indicadores.minutos / 60)
  const minutos = indicadores.minutos % 60

  return (
    <div className="space-y-7">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">
            Olá, {usuario?.nome.split(' ')[0]}!
          </h1>

          <p className="mt-2 text-sm text-muted">
            Acompanhe sua evolução e organize seus estudos.
          </p>
        </div>

        <Button
          variant="secondary"
          carregando={atualizando}
          onClick={() => void atualizar()}
        >
          {!atualizando && (
            <RefreshCw size={16} aria-hidden="true" />
          )}

          Atualizar
        </Button>
      </header>

      {erro ? (
        <div
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-5"
        >
          <div className="flex items-center gap-3 text-red-300">
            <AlertCircle size={22} />
            <h2 className="font-semibold">
              Não foi possível carregar o dashboard
            </h2>
          </div>

          <p className="mt-3 text-sm text-muted">
            {getApiError(erro)}
          </p>

          <Button
            className="mt-4"
            carregando={atualizando}
            onClick={() => void atualizar()}
          >
            Tentar novamente
          </Button>
        </div>
      ) : carregando ? (
        <div
          role="status"
          aria-label="Carregando indicadores"
          className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"
        >
          {Array.from({ length: 4 }, (_, i) => (
            <div
              key={i}
              className="h-36 animate-pulse rounded-xl border border-border bg-surface"
            />
          ))}
        </div>
      ) : (
        <>
          <section
            aria-label="Indicadores de produtividade"
            className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"
          >
            <StatCard
              titulo="Minhas metas"
              valor={indicadores.totalMetas}
              descricao="Metas cadastradas"
              icone={Target}
            />

            <StatCard
              titulo="Total de tarefas"
              valor={indicadores.totalTarefas}
              descricao="Tarefas de todas as metas"
              icone={ListTodo}
              cor="text-violet-400"
            />

            <StatCard
              titulo="Concluídas"
              valor={indicadores.concluidas}
              descricao={`${indicadores.progressoGeral}% das tarefas`}
              icone={CheckCircle2}
              cor="text-success"
            />

            <StatCard
              titulo="Tempo de estudo"
              valor={`${horas}h ${minutos}m`}
              descricao="Tempo registrado nas tarefas"
              icone={Clock}
              cor="text-warning"
            />
          </section>

          <div className="grid gap-5 xl:grid-cols-[1.4fr_1fr]">
            <section className="min-w-0 rounded-xl border border-border bg-surface p-4 sm:p-6">
              <h2 className="text-lg font-semibold">
                Progresso das metas
              </h2>

              <p className="mt-1 text-sm text-muted">
                Acompanhe a conclusão dos seus objetivos.
              </p>

              {metas.length === 0 ? (
                <div className="py-12 text-center">
                  <Target
                    size={38}
                    className="mx-auto mb-4 text-muted"
                    aria-hidden="true"
                  />

                  <p className="font-medium">
                    Nenhuma meta cadastrada
                  </p>

                  <p className="mt-2 text-sm text-muted">
                    Suas metas aparecerão aqui após o cadastro.
                  </p>
                </div>
              ) : (
                <div className="mt-6 space-y-6">
                  {metas.slice(0, 6).map((meta) => (
                    <article key={meta.id}>
                      <div className="mb-2 flex items-center justify-between gap-3">
                        <span className="min-w-0 break-words text-sm font-medium">
                          {meta.titulo}
                        </span>

                        <span className="shrink-0 text-sm text-muted">
                          {meta.progresso.toFixed(0)}%
                        </span>
                      </div>

                      <div
                        role="progressbar"
                        aria-label={`Progresso de ${meta.titulo}`}
                        aria-valuemin={0}
                        aria-valuemax={100}
                        aria-valuenow={meta.progresso}
                        className="h-2.5 overflow-hidden rounded-full bg-border"
                      >
                        <div
                          className="h-full rounded-full bg-primary transition-all duration-500"
                          style={{
                            width: `${meta.progresso}%`,
                          }}
                        />
                      </div>

                      <p className="mt-2 text-xs text-muted">
                        {meta.categoria.nome}
                      </p>
                    </article>
                  ))}
                </div>
              )}
            </section>

            <section className="min-w-0 rounded-xl border border-border bg-surface p-4 sm:p-6">
              <h2 className="text-lg font-semibold">
                Status das tarefas
              </h2>

              <p className="mt-1 text-sm text-muted">
                Distribuição das atividades cadastradas.
              </p>

              {indicadores.totalTarefas === 0 ? (
                <div className="flex h-64 flex-col items-center justify-center text-center">
                  <ListTodo
                    size={38}
                    className="mb-4 text-muted"
                    aria-hidden="true"
                  />

                  <p className="font-medium">
                    Nenhuma tarefa cadastrada
                  </p>

                  <p className="mt-2 text-sm text-muted">
                    O gráfico será preenchido com suas atividades.
                  </p>
                </div>
              ) : (
                <div className="relative mt-4 h-64">
                  <ResponsiveContainer
                    width="100%"
                    height="100%"
                  >
                    <PieChart>
                      <Pie
                        data={dadosGrafico}
                        dataKey="valor"
                        nameKey="nome"
                        innerRadius="60%"
                        outerRadius="85%"
                        paddingAngle={2}
                        isAnimationActive={false}
                        stroke="none"
                      >
                        {dadosGrafico.map((item) => (
                          <Cell
                            key={item.nome}
                            fill={item.cor}
                          />
                        ))}
                      </Pie>

                      <Tooltip
                        contentStyle={{
                          backgroundColor: '#0f172a',
                          borderColor: '#334155',
                          borderRadius: '8px',
                        }}
                        itemStyle={{ color: '#f8fafc' }}
                      />
                    </PieChart>
                  </ResponsiveContainer>

                  <div className="pointer-events-none absolute inset-0 flex flex-col items-center justify-center">
                    <span className="text-3xl font-bold">
                      {indicadores.totalTarefas}
                    </span>

                    <span className="text-xs text-muted">
                      Tarefas
                    </span>
                  </div>
                </div>
              )}

              <div className="space-y-3">
                {dadosGrafico.map((item) => (
                  <div
                    key={item.nome}
                    className="flex items-center justify-between text-sm"
                  >
                    <div className="flex items-center gap-2">
                      <span
                        className="size-2.5 rounded-full"
                        style={{ backgroundColor: item.cor }}
                      />

                      <span className="text-muted">
                        {item.nome}
                      </span>
                    </div>

                    <span className="font-medium">
                      {item.valor}
                    </span>
                  </div>
                ))}
              </div>
            </section>
          </div>
        </>
      )}
    </div>
  )
}
