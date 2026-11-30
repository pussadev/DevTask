package com.devtask.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    private static final String JWT_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI devtaskOpenAPI() {

        return new OpenAPI()

                .info(new Info()

                        .title("DevTask API")

                        .version("1.0.0")

                        .description("""
                                API REST para gerenciamento de metas,
                                tarefas e tecnologias de estudo.

                                Projeto Integrador de Analise e
                                Desenvolvimento de Sistemas.

                                Recursos:
                                - Cadastro e autenticacao JWT
                                - Gerenciamento de metas e tarefas
                                - Acompanhamento de progresso
                                - Fila FIFO
                                - Busca linear e binaria
                                - Bubble Sort e Merge Sort

                                As operacoes de escrita dos catalogos
                                de categorias e tecnologias estao
                                bloqueadas pela politica de seguranca.
                                """)

                        .contact(new Contact()

                                .name("Murilo Pussa de Lima Filho")

                                .url("https://github.com/pussadev/DevTask")
                        )
                )

                .components(new Components()

                        .addSecuritySchemes(
                                JWT_SCHEME,
                                new SecurityScheme()

                                        .type(SecurityScheme.Type.HTTP)

                                        .scheme("bearer")

                                        .bearerFormat("JWT")

                                        .description(
                                                "Informe o token JWT obtido no login."
                                        )
                        )
                );
    }

    @Bean
    public OpenApiCustomizer devtaskSecurityCustomizer() {

        return openApi -> {

            if (openApi.getPaths() == null) {
                return;
            }

            openApi.getPaths().forEach((path, pathItem) ->

                    pathItem.readOperationsMap().forEach(
                            (method, operation) -> {

                                boolean publicEndpoint =
                                        "POST".equals(method.name())
                                        && (
                                            "/api/usuarios".equals(path)
                                            || "/api/auth/login".equals(path)
                                        );

                                if (publicEndpoint) {

                                    operation.setSecurity(List.of());

                                } else if (path.startsWith("/api/")) {

                                    operation.setSecurity(
                                            List.of(
                                                    new SecurityRequirement()
                                                            .addList(JWT_SCHEME)
                                            )
                                    );
                                }
                            }
                    )
            );
        };
    }
}