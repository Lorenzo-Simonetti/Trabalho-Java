package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Dados para cadastro ou atualização de mesa")
public record MesaDTO(
        @Schema(description = "Número inteiro da mesa, único no restaurante", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Positive Integer numero,
        @Schema(description = "Capacidade de 1 a 20 pessoas", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Min(1) @Max(20) Integer capacidade,
        @Schema(description = "Identificador do restaurante atual da mesa", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long restauranteId,
        @Schema(description = "Estado da mesa; omita para mantê-lo") Boolean ativo
) {
}
