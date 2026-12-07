package trabalhojava.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Endereço do restaurante")
public record EnderecoDTO(
        @Schema(description = "Rua", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String rua,
        @Schema(description = "Número", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String numero,
        @Schema(description = "Bairro", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String bairro,
        @Schema(description = "Cidade", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(max = 255) String cidade,
        @Schema(description = "Unidade federativa com dois caracteres", example = "SP", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Size(min = 2, max = 2) String uf,
        @Schema(description = "CEP com oito dígitos, com ou sem hífen", example = "12345-678", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank @Pattern(regexp = "\\d{5}-?\\d{3}") String cep,
        @Schema(description = "Complemento opcional") @Size(max = 255) String complemento
) {
}
