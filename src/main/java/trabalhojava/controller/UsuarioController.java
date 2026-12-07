package trabalhojava.controller;

import trabalhojava.dto.UsuarioAtualizacaoDTO;
import trabalhojava.dto.UsuarioCadastroDTO;
import trabalhojava.dto.UsuarioCadastroPublicoDTO;
import trabalhojava.dto.UsuarioRespostaDTO;
import trabalhojava.exception.TratadorExcecoes.ErroResposta;
import trabalhojava.service.UsuarioService;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuários", description = "Operações de gerenciamento de usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Operation(summary = "Cadastrar cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado", headers = @Header(name = "Location", description = "Endereço do cliente criado")),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioRespostaDTO> cadastrarCliente(@Valid @RequestBody UsuarioCadastroPublicoDTO dados) {
        UsuarioRespostaDTO usuario = usuarioService.cadastrarCliente(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentContextPath().path("/usuarios/{id}")
                .buildAndExpand(usuario.id()).toUri();
        return ResponseEntity.created(localizacao).body(usuario);
    }

    @Operation(summary = "Cadastrar usuário", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuário cadastrado", headers = @Header(name = "Location", description = "Endereço do usuário criado")),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> cadastrar(@Valid @RequestBody UsuarioCadastroDTO dados) {
        UsuarioRespostaDTO usuario = usuarioService.cadastrar(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(usuario.id()).toUri();
        return ResponseEntity.created(localizacao).body(usuario);
    }

    @Operation(summary = "Listar usuários", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponse(responseCode = "200", description = "Lista de usuários")
    @GetMapping
    public ResponseEntity<List<UsuarioRespostaDTO>> listar() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @Operation(summary = "Buscar usuário pelo identificador", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> buscar(@Parameter(description = "Identificador do usuário") @PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscar(id));
    }

    @Operation(summary = "Atualizar usuário", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "E-mail duplicado ou alteração incompatível com os vínculos", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(@Parameter(description = "Identificador do usuário") @PathVariable Long id,
                                                       @Valid @RequestBody UsuarioAtualizacaoDTO dados) {
        return ResponseEntity.ok(usuarioService.atualizar(id, dados));
    }

    @Operation(summary = "Excluir usuário sem vínculos com reservas ou restaurantes", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Usuário excluído", content = @Content),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Usuário vinculado a reservas ou restaurantes", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador do usuário") @PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Desativar usuário", security = @SecurityRequirement(name = "bearerAuth"), responses = {
            @ApiResponse(responseCode = "401", description = "Autenticação necessária ou inválida", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "403", description = "Acesso negado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErroResposta.class)))
    })
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuário desativado"),
            @ApiResponse(responseCode = "400", description = "Identificador inválido", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "409", description = "Usuário vinculado a restaurantes", content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    @PatchMapping("/{id}/desativar")
    public ResponseEntity<UsuarioRespostaDTO> desativar(@Parameter(description = "Identificador do usuário") @PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.desativar(id));
    }
}
