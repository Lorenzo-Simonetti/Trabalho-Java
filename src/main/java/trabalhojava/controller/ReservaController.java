package trabalhojava.controller;

import trabalhojava.dto.MesaRespostaDTO;
import trabalhojava.dto.ReservaAtualizacaoDTO;
import trabalhojava.dto.ReservaCadastroDTO;
import trabalhojava.dto.ReservaRespostaDTO;
import trabalhojava.exception.TratadorExcecoes.ErroResposta;
import trabalhojava.service.ReservaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Reservas", description = "Operações de gerenciamento de reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @Operation(summary = "Cadastrar reserva pendente", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reserva cadastrada", headers = @Header(name = "Location", description = "Endereço da reserva criada")),
            @ApiResponse(responseCode = "400", description = "Dados ou data inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Cliente ou mesa não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Conflito com disponibilidade, capacidade ou estado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PostMapping("/reservas")
    public ResponseEntity<ReservaRespostaDTO> cadastrar(@Valid @RequestBody ReservaCadastroDTO dados) {
        ReservaRespostaDTO reserva = reservaService.cadastrar(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(reserva.id()).toUri();
        return ResponseEntity.created(localizacao).body(reserva);
    }

    @Operation(summary = "Listar reservas", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponse(responseCode = "200", description = "Lista de reservas")
    @GetMapping("/reservas")
    public ResponseEntity<List<ReservaRespostaDTO>> listar() {
        return ResponseEntity.ok(reservaService.listar());
    }

    @Operation(summary = "Buscar reserva pelo identificador", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva encontrada"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/reservas/{id}")
    public ResponseEntity<ReservaRespostaDTO> buscar(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.buscar(id));
    }

    @Operation(summary = "Atualizar reserva pendente sem trocar o cliente", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados ou data inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva, cliente ou mesa não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Conflito de situação, cliente, disponibilidade, capacidade ou estado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PutMapping("/reservas/{id}")
    public ResponseEntity<ReservaRespostaDTO> atualizar(@Parameter(description = "Identificador da reserva") @PathVariable Long id,
                                                        @Valid @RequestBody ReservaAtualizacaoDTO dados) {
        return ResponseEntity.ok(reservaService.atualizar(id, dados));
    }

    @Operation(summary = "Excluir reserva", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Reserva excluída", content = @Content),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        reservaService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Confirmar reserva pendente", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva confirmada"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Transição inválida ou reserva incompatível com o estado atual", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PatchMapping("/reservas/{id}/confirmar")
    public ResponseEntity<ReservaRespostaDTO> confirmar(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.confirmar(id));
    }

    @Operation(summary = "Rejeitar reserva pendente", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva rejeitada"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Transição inválida", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PatchMapping("/reservas/{id}/rejeitar")
    public ResponseEntity<ReservaRespostaDTO> rejeitar(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.rejeitar(id));
    }

    @Operation(summary = "Cancelar reserva pendente ou confirmada", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva cancelada"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Transição inválida", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PatchMapping("/reservas/{id}/cancelar")
    public ResponseEntity<ReservaRespostaDTO> cancelar(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }

    @Operation(summary = "Concluir reserva confirmada após o fim da noite", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva concluída"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Reserva não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Transição inválida ou noite ainda não encerrada", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PatchMapping("/reservas/{id}/concluir")
    public ResponseEntity<ReservaRespostaDTO> concluir(@Parameter(description = "Identificador da reserva") @PathVariable Long id) {
        return ResponseEntity.ok(reservaService.concluir(id));
    }

    @Operation(summary = "Listar mesas disponíveis para uma noite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mesas disponíveis"),
            @ApiResponse(responseCode = "400", description = "Data ou quantidade inválida", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Restaurante inativo ou horário indisponível", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/restaurantes/{id}/mesas/disponiveis")
    public ResponseEntity<List<MesaRespostaDTO>> listarDisponiveis(
            @Parameter(description = "Identificador do restaurante") @PathVariable Long id,
            @Parameter(description = "Data da noite reservada", example = "2027-01-10")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @Parameter(description = "Quantidade de pessoas", example = "4") @RequestParam Integer quantidadePessoas) {
        return ResponseEntity.ok(reservaService.listarDisponiveis(id, data, quantidadePessoas));
    }
}
