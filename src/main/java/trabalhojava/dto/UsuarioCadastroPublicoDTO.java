package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;

@Schema(description = "Cadastro público de cliente")
public record UsuarioCadastroPublicoDTO(
        @Schema(description = "Nome do cliente", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(min = 3, max = 30) String nome,
        @Schema(description = "E-mail único", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Email @Size(max = 255) String email,
        @Schema(description = "Senha com pelo menos 8 caracteres e até 72 bytes em UTF-8", accessMode = Schema.AccessMode.WRITE_ONLY, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 8) String senha,
        @Schema(description = "Telefone", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String telefone,
        @Schema(hidden = true) @Null(message = "não deve ser informado") Object perfil,
        @Schema(hidden = true) @Null(message = "não deve ser informado") Object ativo
) {
}
