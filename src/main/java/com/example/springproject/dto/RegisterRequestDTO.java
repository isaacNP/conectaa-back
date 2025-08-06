package com.example.springproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Dados para registro de novo usuário")
public class RegisterRequestDTO {
    @Schema(description = "Nome de usuário", example = "novouser")
    private String username;

    @Schema(description = "Senha do usuário", example = "senha123")
    private String password;

    @Schema(description = "Email do usuário", example = "user@example.com")
    private String email;
}
