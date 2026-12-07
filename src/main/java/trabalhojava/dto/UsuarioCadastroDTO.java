package trabalhojava.dto;

import trabalhojava.model.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastro de usuário")
public record UsuarioCadastroDTO(
        @Schema(description = "Nome do usuário", example = "Maria Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 3, max = 30) String nome,
        @Schema(description = "E-mail único", example = "maria@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Email @Size(max = 255) String email,
        @Schema(description = "Senha com pelo menos 8 caracteres e até 72 bytes em UTF-8", accessMode = Schema.AccessMode.WRITE_ONLY, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 8) String senha,
        @Schema(description = "Telefone de contato", example = "11999999999", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 255) String telefone,
        @Schema(description = "Perfil do usuário", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull PerfilUsuario perfil
) {
}
