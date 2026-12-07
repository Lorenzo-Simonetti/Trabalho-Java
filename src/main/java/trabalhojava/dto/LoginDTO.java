package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de acesso")
public record LoginDTO(
        @Schema(description = "E-mail do usuário", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank String email,
        @Schema(description = "Senha do usuário", accessMode = Schema.AccessMode.WRITE_ONLY, requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank String senha
) {
}
