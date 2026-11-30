
export interface Usuario {
  id: number
  nome: string
  email: string
}

export interface LoginRequest {
  email: string
  senha: string
}

export interface LoginResponse {
  token: string
  tipo: string
  expiresIn: number
  usuario: Usuario
}

export interface CadastroRequest {
  nome: string
  email: string
  senha: string
}

export interface Categoria {
  id: number
  nome: string
}

export interface Tecnologia {
  id: number
  nome: string
}

export type Prioridade = 1 | 2 | 3

export type StatusTarefa =
  | 'PENDENTE'
  | 'EM_ANDAMENTO'
  | 'CONCLUIDA'

export interface Meta {
  id: number
  titulo: string
  prazo: string
  prioridade: Prioridade
  progresso: number
  categoria: Categoria
  tecnologias: Tecnologia[]
}

export interface MetaRequest {
  titulo: string
  categoriaId: number
  prazo: string
  prioridade: Prioridade
  tecnologiaIds: number[]
}

export interface Tarefa {
  id: number
  metaId: number
  titulo: string
  prazo: string
  status: StatusTarefa
  minutos: number
  criadaEm: string
}

export interface TarefaRequest {
  titulo: string
  prazo: string
  status: StatusTarefa
  minutos: number
}

export interface ApiError {
  timestamp: string
  status: number
  erro: string
  mensagem: string
  caminho: string
  campos: Record<string, string>
}
