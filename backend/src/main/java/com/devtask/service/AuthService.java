
package com.devtask.service;

import com.devtask.dto.LoginRequestDTO;
import com.devtask.dto.LoginResponseDTO;
import com.devtask.dto.UsuarioResponseDTO;
import com.devtask.exception.CredenciaisInvalidasException;
import com.devtask.model.Usuario;
import com.devtask.repository.UsuarioRepository;
import com.devtask.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO autenticar(LoginRequestDTO dto) {

        String email = dto.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        if (dto.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CredenciaisInvalidasException(
                    "E-mail ou senha inválidos"
            );
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() ->
                        new CredenciaisInvalidasException(
                                "E-mail ou senha inválidos"
                        )
                );

        if (!passwordEncoder.matches(
                dto.senha(),
                usuario.getSenhaHash()
        )) {
            throw new CredenciaisInvalidasException(
                    "E-mail ou senha inválidos"
            );
        }

        String token = jwtService.gerarToken(
                usuario.getId()
        );

        UsuarioResponseDTO usuarioDTO =
                new UsuarioResponseDTO(
                        usuario.getId(),
                        usuario.getNome(),
                        usuario.getEmail()
                );

        return new LoginResponseDTO(
                token,
                "Bearer",
                jwtService.getExpiracaoEmSegundos(),
                usuarioDTO
        );
    }
}
