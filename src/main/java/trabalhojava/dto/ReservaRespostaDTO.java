package trabalhojava.dto;

import trabalhojava.model.SituacaoReserva;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "Dados da reserva")
public record ReservaRespostaDTO(
        @Schema(description = "Identificador da reserva") Long id,
        @Schema(description = "Identificador do cliente") Long clienteId,
        @Schema(description = "Identificador da mesa") Long mesaId,
        @Schema(description = "Data da noite reservada") LocalDate data,
        @Schema(description = "Quantidade de pessoas") Integer quantidadePessoas,
        @Schema(description = "Situação da reserva") SituacaoReserva situacao
) {
}
