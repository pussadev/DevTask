
export function formatarData(data: string): string {
  const partes = data.slice(0, 10).split('-')

  if (partes.length !== 3) {
    return data
  }

  const [ano, mes, dia] = partes

  return `${dia}/${mes}/${ano}`
}

export function formatarTempo(minutos: number): string {
  const horas = Math.floor(minutos / 60)
  const restante = minutos % 60

  return `${horas}h ${restante}m`
}

export function formatarPrioridade(
  prioridade: number,
): string {
  switch (prioridade) {
    case 3:
      return 'Alta'
    case 2:
      return 'Média'
    case 1:
      return 'Baixa'
    default:
      return 'Não definida'
  }
}

export function corPrioridade(
  prioridade: number,
): string {
  switch (prioridade) {
    case 3:
      return 'bg-red-500/10 text-red-400'
    case 2:
      return 'bg-amber-500/10 text-amber-400'
    case 1:
      return 'bg-green-500/10 text-green-400'
    default:
      return 'bg-border text-muted'
  }
}
