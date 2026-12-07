package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Schema(description = "Dados para atualização de reserva pendente")
public record ReservaAtualizacaoDTO(
        @Schema(description = "Identificador do cliente atual", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull Long clienteId,
        @Schema(description = "Identificador da mesa", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull Long mesaId,
        @Schema(description = "Data da noite reservada", example = "2027-01-10", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull LocalDate data,
        @Schema(description = "Quantidade inteira de pessoas", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Positive Integer quantidadePessoas,
        @Schema(hidden = true) @Null(message = "não deve ser informada") String situacao
) {
}
