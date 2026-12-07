package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

@Schema(description = "Dados para cadastro ou atualização de restaurante")
public record RestauranteDTO(
        @Schema(description = "Nome do restaurante", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(min = 3, max = 50) String nome,
        @Schema(description = "Descrição opcional") @Size(max = 255) String descricao,
        @Schema(description = "Telefone de contato", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String telefone,
        @Schema(description = "Endereço do restaurante", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull @Valid EnderecoDTO endereco,
        @Schema(description = "Horário de abertura", example = "18:00", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull LocalTime horarioAbertura,
        @Schema(description = "Horário de fechamento", example = "23:00", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull LocalTime horarioFechamento,
        @Schema(description = "Identificador de um gerente ativo", requiredMode = Schema.RequiredMode.REQUIRED) @NotNull Long gerenteId,
        @Schema(description = "Estado do restaurante; omita para mantê-lo") Boolean ativo
) {
}
