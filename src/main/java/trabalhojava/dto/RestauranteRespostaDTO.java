package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalTime;

@Schema(description = "Dados do restaurante")
public record RestauranteRespostaDTO(
        @Schema(description = "Identificador do restaurante") Long id,
        @Schema(description = "Nome do restaurante") String nome,
        @Schema(description = "Descrição do restaurante") String descricao,
        @Schema(description = "Telefone de contato") String telefone,
        @Schema(description = "Endereço do restaurante") EnderecoDTO endereco,
        @Schema(description = "Horário de abertura") LocalTime horarioAbertura,
        @Schema(description = "Horário de fechamento") LocalTime horarioFechamento,
        @Schema(description = "Indica se o restaurante está ativo") Boolean ativo,
        @Schema(description = "Identificador do gerente responsável") Long gerenteId
) {
}
