package trabalhojava.dto;

import trabalhojava.model.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados públicos do usuário")
public record UsuarioRespostaDTO(
        @Schema(description = "Identificador do usuário") Long id,
        @Schema(description = "Nome do usuário") String nome,
        @Schema(description = "E-mail do usuário") String email,
        @Schema(description = "Telefone de contato") String telefone,
        @Schema(description = "Perfil do usuário") PerfilUsuario perfil,
        @Schema(description = "Indica se o usuário está ativo") Boolean ativo
) {
}
