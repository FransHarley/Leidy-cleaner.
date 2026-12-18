package br.com.leidycleaner.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlterarPropriaSenhaRequest(
        @NotBlank(message = "senhaAtual e obrigatoria")
        String senhaAtual,

        @NotBlank(message = "novaSenha e obrigatoria")
        @Size(min = 8, max = 120, message = "novaSenha deve ter entre 8 e 120 caracteres")
        String novaSenha
) {
}
