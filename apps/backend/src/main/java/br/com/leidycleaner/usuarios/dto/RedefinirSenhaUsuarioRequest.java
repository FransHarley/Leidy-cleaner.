package br.com.leidycleaner.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaUsuarioRequest(
        @NotBlank(message = "senha e obrigatoria")
        @Size(min = 8, max = 120, message = "senha deve ter entre 8 e 120 caracteres")
        String senha
) {
}
