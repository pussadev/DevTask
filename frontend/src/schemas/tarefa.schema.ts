
import { z } from 'zod'

export const tarefaSchema = z.object({
  titulo: z
    .string()
    .trim()
    .min(1, 'Informe o título da tarefa.')
    .max(120, 'O título deve ter até 120 caracteres.'),

  prazo: z
    .iso
    .date('Informe um prazo válido.'),

  status: z.enum([
    'PENDENTE',
    'EM_ANDAMENTO',
    'CONCLUIDA',
  ]),

  minutos: z
    .number()
    .int('Informe um número inteiro.')
    .min(0, 'O tempo não pode ser negativo.')
    .max(2147483647, 'Tempo acima do limite permitido.'),
})

export const tarefaCadastroSchema = tarefaSchema.extend({
  metaId: z
    .number()
    .int()
    .positive('Selecione uma meta.'),
})

export type TarefaFormData = z.infer<typeof tarefaSchema>

export type TarefaCadastroFormData =
  z.infer<typeof tarefaCadastroSchema>
