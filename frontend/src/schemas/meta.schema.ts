
import { z } from 'zod'

export const metaSchema = z.object({
  titulo: z
    .string()
    .trim()
    .min(1, 'Informe o título da meta.')
    .max(120, 'O título deve ter até 120 caracteres.'),

  categoriaId: z
    .number()
    .int()
    .positive('Selecione uma categoria.'),

  prazo: z
    .iso
    .date('Informe um prazo válido.'),

  prioridade: z.union([
    z.literal(1),
    z.literal(2),
    z.literal(3),
  ]),

  tecnologiaIds: z.array(
    z.number().int().positive(),
  ),
})

export type MetaFormInput = z.input<typeof metaSchema>

export type MetaFormData = z.output<typeof metaSchema>
