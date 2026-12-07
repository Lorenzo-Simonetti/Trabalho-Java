package trabalhojava.service;

import trabalhojava.dto.UsuarioAtualizacaoDTO;
import trabalhojava.dto.UsuarioCadastroDTO;
import trabalhojava.dto.UsuarioCadastroPublicoDTO;
import trabalhojava.dto.UsuarioRespostaDTO;
import trabalhojava.model.PerfilUsuario;
import trabalhojava.model.Usuario;
import trabalhojava.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificadorSenha;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder codificadorSenha) {
        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = codificadorSenha;
    }

    @Transactional
    public UsuarioRespostaDTO cadastrarCliente(UsuarioCadastroPublicoDTO dados) {
        return cadastrar(new UsuarioCadastroDTO(dados.nome(), dados.email(), dados.senha(), dados.telefone(), PerfilUsuario.CLIENTE));
    }

    @Transactional
    public UsuarioRespostaDTO cadastrar(UsuarioCadastroDTO dados) {
        if (usuarioRepository.existsByEmail(dados.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setSenha(codificarSenha(dados.senha()));
        usuario.setTelefone(dados.telefone());
        usuario.setPerfil(dados.perfil());
        return paraResposta(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioRespostaDTO> listar() {
        List<UsuarioRespostaDTO> resposta = new ArrayList<>();
        for (Usuario usuario : usuarioRepository.findAll()) {
            resposta.add(paraResposta(usuario));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public UsuarioRespostaDTO buscar(Long id) {
        Usuario usuario = buscarUsuario(id);
        exigirProprioOuAdministrador(id);
        return paraResposta(usuario);
    }

    @Transactional
    public UsuarioRespostaDTO atualizar(Long id, UsuarioAtualizacaoDTO dados) {
        Usuario usuario = buscarUsuarioComBloqueio(id);
        exigirProprioOuAdministrador(id);
        if (exigirAutenticado().getPerfil() != PerfilUsuario.ADMINISTRADOR
                && (dados.perfil() != usuario.getPerfil() || dados.ativo() != null && !dados.ativo().equals(usuario.getAtivo()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido alterar perfil ou estado de ativação");
        }
        if (usuarioRepository.existsByEmailAndIdNot(dados.email(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        if (usuario.getPerfil() == PerfilUsuario.GERENTE && dados.perfil() != PerfilUsuario.GERENTE
                && usuarioRepository.existsByIdAndRestaurantesIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Gerente vinculado a restaurantes não pode alterar o perfil");
        }
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE && dados.perfil() != PerfilUsuario.CLIENTE
                && usuarioRepository.existsByIdAndReservasIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cliente vinculado a reservas não pode alterar o perfil");
        }
        if (Boolean.FALSE.equals(dados.ativo())) {
            validarDesativacao(id);
        }

        usuario.setNome(dados.nome());
        usuario.setEmail(dados.email());
        usuario.setTelefone(dados.telefone());
        usuario.setPerfil(dados.perfil());
        if (dados.senha() != null) {
            usuario.setSenha(codificarSenha(dados.senha()));
        }
        if (dados.ativo() != null) {
            usuario.setAtivo(dados.ativo());
        }
        return paraResposta(usuarioRepository.save(usuario));
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarUsuario(id);
        if (usuarioRepository.existsByIdAndRestaurantesIsNotEmpty(id)
                || usuarioRepository.existsByIdAndReservasIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuário vinculado a reservas ou restaurantes");
        }
        usuarioRepository.delete(usuario);
    }

    @Transactional
    public UsuarioRespostaDTO desativar(Long id) {
        Usuario usuario = buscarUsuarioComBloqueio(id);
        validarDesativacao(id);
        usuario.setAtivo(false);
        return paraResposta(usuarioRepository.save(usuario));
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    private Usuario buscarUsuarioComBloqueio(Long id) {
        return usuarioRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    private void validarDesativacao(Long id) {
        if (usuarioRepository.existsByIdAndRestaurantesIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuário vinculado a restaurantes não pode ser desativado");
        }
    }

    private String codificarSenha(String senha) {
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha deve ter no máximo 72 bytes em UTF-8");
        }
        return codificadorSenha.encode(senha);
    }

    private UsuarioRespostaDTO paraResposta(Usuario usuario) {
        return new UsuarioRespostaDTO(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getTelefone(), usuario.getPerfil(), usuario.getAtivo());
    }
    private Usuario usuarioAtual() {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao != null && autenticacao.isAuthenticated()
                && autenticacao.getPrincipal() instanceof Usuario usuario) {
            return usuario;
        }
        return null;
    }

    private Usuario exigirAutenticado() {
        Usuario usuario = usuarioAtual();
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticação necessária");
        }
        return usuario;
    }

    private void exigirProprioOuAdministrador(Long id) {
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR && !usuario.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
    }

}
