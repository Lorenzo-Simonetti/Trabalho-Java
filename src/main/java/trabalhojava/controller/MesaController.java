package trabalhojava.controller;

import trabalhojava.dto.MesaDTO;
import trabalhojava.dto.MesaRespostaDTO;
import trabalhojava.exception.TratadorExcecoes.ErroResposta;
import trabalhojava.service.MesaService;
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
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@Tag(name = "Mesas", description = "Operações de gerenciamento de mesas")
public class MesaController {

    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @Operation(summary = "Cadastrar mesa", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Mesa cadastrada", headers = @Header(name = "Location", description = "Endereço da mesa criada")),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Número de mesa já cadastrado no restaurante", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PostMapping("/mesas")
    public ResponseEntity<MesaRespostaDTO> cadastrar(@Valid @RequestBody MesaDTO dados) {
        MesaRespostaDTO mesa = mesaService.cadastrar(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(mesa.id()).toUri();
        return ResponseEntity.created(localizacao).body(mesa);
    }

    @Operation(summary = "Listar mesas", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponse(responseCode = "200", description = "Lista de mesas")
    @GetMapping("/mesas")
    public ResponseEntity<List<MesaRespostaDTO>> listar() {
        return ResponseEntity.ok(mesaService.listar());
    }

    @Operation(summary = "Buscar mesa pelo identificador", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mesa encontrada"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Mesa não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/mesas/{id}")
    public ResponseEntity<MesaRespostaDTO> buscar(@Parameter(description = "Identificador da mesa") @PathVariable Long id) {
        return ResponseEntity.ok(mesaService.buscar(id));
    }

    @Operation(summary = "Listar mesas de um restaurante", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de mesas do restaurante"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/restaurantes/{id}/mesas")
    public ResponseEntity<List<MesaRespostaDTO>> listarPorRestaurante(@Parameter(description = "Identificador do restaurante") @PathVariable Long id) {
        return ResponseEntity.ok(mesaService.listarPorRestaurante(id));
    }

    @Operation(summary = "Atualizar mesa sem trocar de restaurante", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mesa atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Mesa ou restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Número duplicado, transferência ou alteração incompatível com reservas", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PutMapping("/mesas/{id}")
    public ResponseEntity<MesaRespostaDTO> atualizar(@Parameter(description = "Identificador da mesa") @PathVariable Long id,
                                                     @Valid @RequestBody MesaDTO dados) {
        return ResponseEntity.ok(mesaService.atualizar(id, dados));
    }

    @Operation(summary = "Excluir mesa sem histórico de reservas", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Mesa excluída", content = @Content),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Mesa não encontrada", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Mesa possui histórico de reservas", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @DeleteMapping("/mesas/{id}")
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador da mesa") @PathVariable Long id) {
        mesaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
