package trabalhojava.controller;

import trabalhojava.dto.RestauranteDTO;
import trabalhojava.dto.RestauranteRespostaDTO;
import trabalhojava.exception.TratadorExcecoes.ErroResposta;
import trabalhojava.service.RestauranteService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/restaurantes")
@Tag(name = "Restaurantes", description = "Operações de gerenciamento de restaurantes")
public class RestauranteController {

    private final RestauranteService restauranteService;

    public RestauranteController(RestauranteService restauranteService) {
        this.restauranteService = restauranteService;
    }

    @Operation(summary = "Cadastrar restaurante", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Restaurante cadastrado", headers = @Header(name = "Location", description = "Endereço do restaurante criado")),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Gerente não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Gerente inativo ou com perfil incompatível", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PostMapping
    public ResponseEntity<RestauranteRespostaDTO> cadastrar(@Valid @RequestBody RestauranteDTO dados) {
        RestauranteRespostaDTO restaurante = restauranteService.cadastrar(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(restaurante.id()).toUri();
        return ResponseEntity.created(localizacao).body(restaurante);
    }

    @Operation(summary = "Listar restaurantes")
    @ApiResponse(responseCode = "200", description = "Lista de restaurantes")
    @GetMapping
    public ResponseEntity<List<RestauranteRespostaDTO>> listar() {
        return ResponseEntity.ok(restauranteService.listar());
    }

    @Operation(summary = "Buscar restaurante pelo identificador")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Restaurante encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<RestauranteRespostaDTO> buscar(@Parameter(description = "Identificador do restaurante") @PathVariable Long id) {
        return ResponseEntity.ok(restauranteService.buscar(id));
    }

    @Operation(summary = "Atualizar restaurante", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Restaurante atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante ou gerente não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Gerente inválido ou alteração incompatível com reservas", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<RestauranteRespostaDTO> atualizar(@Parameter(description = "Identificador do restaurante") @PathVariable Long id,
                                                            @Valid @RequestBody RestauranteDTO dados) {
        return ResponseEntity.ok(restauranteService.atualizar(id, dados));
    }

    @Operation(summary = "Excluir restaurante sem mesas vinculadas", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Restaurante excluído", content = @Content),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Restaurante não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Restaurante vinculado a mesas", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador do restaurante") @PathVariable Long id) {
        restauranteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
