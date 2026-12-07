package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acesso")
public record TokenDTO(
        @Schema(description = "Token JWT") String token,
        @Schema(description = "Tipo de autenticação") String tipo,
        @Schema(description = "Validade em segundos") long expiraEm
) {
}
