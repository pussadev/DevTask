
package com.devtask.service;

import com.devtask.dto.UsuarioRequestDTO;
import com.devtask.dto.UsuarioResponseDTO;

import com.devtask.exception.ConflitoException;
import com.devtask.exception.RegraNegocioException;
import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.Usuario;
import com.devtask.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {

        String nome = dto.nome().strip();

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(email)) {

            throw new ConflitoException(
                    "Este e-mail já está cadastrado"
            );
        }

        if (dto.senha()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new RegraNegocioException(
                    "A senha deve ter até 72 bytes"
            );
        }

        String senhaHash = passwordEncoder.encode(dto.senha());

        Usuario usuario = new Usuario(
                nome,
                email,
                senhaHash
        );

        Usuario usuarioSalvo =
                usuarioRepository.save(usuario);

        return converterParaDTO(usuarioSalvo);
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Integer id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Usuário não encontrado"
                        )
                );

        return converterParaDTO(usuario);
    }

    private UsuarioResponseDTO converterParaDTO(
            Usuario usuario
    ) {

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );
    }
}
