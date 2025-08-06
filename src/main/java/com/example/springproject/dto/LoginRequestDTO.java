package com.example.springproject.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Dados para login")
public class LoginRequestDTO {

    @Schema(description = "Nome de usuário", example = "admin")
    private String username;

    @Schema(description = "Senha do usuário", example = "admin123")
    private String password;
}
