package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados da mesa")
public record MesaRespostaDTO(
        @Schema(description = "Identificador da mesa") Long id,
        @Schema(description = "Número da mesa") Integer numero,
        @Schema(description = "Capacidade em pessoas") Integer capacidade,
        @Schema(description = "Indica se a mesa está ativa") Boolean ativo,
        @Schema(description = "Identificador do restaurante") Long restauranteId
) {
}
