
import { z } from 'zod'

export const loginSchema = z.object({
  email: z
    .string()
    .trim()
    .email('Informe um e-mail válido.')
    .max(254, 'E-mail muito longo.'),

  senha: z
    .string()
    .min(1, 'Informe sua senha.')
    .max(64, 'Senha muito longa.'),
})

export const cadastroSchema = z
  .object({
    nome: z
      .string()
      .trim()
      .min(1, 'Informe seu nome.')
      .max(100, 'O nome deve ter até 100 caracteres.'),

    email: z
      .string()
      .trim()
      .email('Informe um e-mail válido.')
      .max(254, 'E-mail muito longo.'),

    senha: z
      .string()
      .min(8, 'A senha deve ter pelo menos 8 caracteres.')
      .max(64, 'A senha deve ter até 64 caracteres.')
      .refine(
        (senha) =>
          new TextEncoder().encode(senha).length <= 72,
        'A senha ultrapassa o limite de 72 bytes.',
      ),

    confirmarSenha: z
      .string()
      .min(1, 'Confirme sua senha.'),
  })
  .refine(
    (dados) => dados.senha === dados.confirmarSenha,
    {
      message: 'As senhas não coincidem.',
      path: ['confirmarSenha'],
    },
  )

export type LoginFormData = z.infer<typeof loginSchema>

export type CadastroFormData = z.infer<
  typeof cadastroSchema
>
