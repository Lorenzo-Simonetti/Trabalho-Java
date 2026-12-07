package trabalhojava.service;

import trabalhojava.dto.EnderecoDTO;
import trabalhojava.dto.RestauranteDTO;
import trabalhojava.dto.RestauranteRespostaDTO;
import trabalhojava.model.Endereco;
import trabalhojava.model.PerfilUsuario;
import trabalhojava.model.Restaurante;
import trabalhojava.model.Usuario;
import trabalhojava.repository.RestauranteRepository;
import trabalhojava.repository.UsuarioRepository;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RestauranteService {

    private final RestauranteRepository restauranteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservaService reservaService;

    public RestauranteService(RestauranteRepository restauranteRepository, UsuarioRepository usuarioRepository,
                              ReservaService reservaService) {
        this.restauranteRepository = restauranteRepository;
        this.usuarioRepository = usuarioRepository;
        this.reservaService = reservaService;
    }

    @Transactional
    public RestauranteRespostaDTO cadastrar(RestauranteDTO dados) {
        validarHorarios(dados.horarioAbertura(), dados.horarioFechamento());
        Usuario gerente = buscarGerente(dados.gerenteId());
        Restaurante restaurante = new Restaurante();
        restaurante.setNome(dados.nome());
        restaurante.setDescricao(dados.descricao());
        restaurante.setTelefone(dados.telefone());
        restaurante.setEndereco(paraEndereco(dados.endereco()));
        restaurante.setHorarioAbertura(dados.horarioAbertura());
        restaurante.setHorarioFechamento(dados.horarioFechamento());
        restaurante.setGerente(gerente);
        return paraResposta(restauranteRepository.save(restaurante));
    }

    @Transactional(readOnly = true)
    public List<RestauranteRespostaDTO> listar() {
        Usuario usuario = usuarioAtual();
        List<Restaurante> restaurantes;
        if (usuario == null || usuario.getPerfil() == PerfilUsuario.CLIENTE) {
            restaurantes = restauranteRepository.findByAtivoTrue();
        } else if (usuario.getPerfil() == PerfilUsuario.GERENTE) {
            restaurantes = restauranteRepository.findByGerenteId(usuario.getId());
        } else {
            restaurantes = restauranteRepository.findAll();
        }
        List<RestauranteRespostaDTO> resposta = new ArrayList<>();
        for (Restaurante restaurante : restaurantes) {
            resposta.add(paraResposta(restaurante));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public RestauranteRespostaDTO buscar(Long id) {
        Restaurante restaurante = buscarRestaurante(id);
        Usuario usuario = usuarioAtual();
        if (usuario != null && usuario.getPerfil() == PerfilUsuario.GERENTE) {
            exigirGerenteOuAdministrador(restaurante);
        } else if ((usuario == null || usuario.getPerfil() == PerfilUsuario.CLIENTE) && !Boolean.TRUE.equals(restaurante.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado");
        }
        return paraResposta(restaurante);
    }

    @Transactional
    public RestauranteRespostaDTO atualizar(Long id, RestauranteDTO dados) {
        validarHorarios(dados.horarioAbertura(), dados.horarioFechamento());
        Usuario gerente = buscarGerente(dados.gerenteId());
        Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        boolean alterarHorarios = !restaurante.getHorarioAbertura().equals(dados.horarioAbertura())
                || !restaurante.getHorarioFechamento().equals(dados.horarioFechamento());
        boolean desativar = Boolean.FALSE.equals(dados.ativo()) && Boolean.TRUE.equals(restaurante.getAtivo());
        if ((alterarHorarios || desativar) && reservaService.possuiReservasNaoEncerradas(restaurante)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Restaurante possui reservas com noites não encerradas");
        }
        restaurante.setNome(dados.nome());
        restaurante.setDescricao(dados.descricao());
        restaurante.setTelefone(dados.telefone());
        restaurante.setEndereco(paraEndereco(dados.endereco()));
        restaurante.setHorarioAbertura(dados.horarioAbertura());
        restaurante.setHorarioFechamento(dados.horarioFechamento());
        restaurante.setGerente(gerente);
        if (dados.ativo() != null) {
            restaurante.setAtivo(dados.ativo());
        }
        return paraResposta(restauranteRepository.save(restaurante));
    }

    @Transactional
    public void excluir(Long id) {
        Restaurante restaurante = buscarRestaurante(id);
        if (restauranteRepository.existsByIdAndMesasIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Restaurante vinculado a mesas");
        }
        restauranteRepository.delete(restaurante);
    }

    private Restaurante buscarRestaurante(Long id) {
        return restauranteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
    }

    private Usuario buscarGerente(Long id) {
        Usuario gerente = usuarioRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gerente não encontrado"));
        if (!Boolean.TRUE.equals(gerente.getAtivo()) || gerente.getPerfil() != PerfilUsuario.GERENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O responsável deve ser um gerente ativo");
        }
        return gerente;
    }

    private void validarHorarios(LocalTime abertura, LocalTime fechamento) {
        if (abertura.equals(fechamento)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horários de abertura e fechamento devem ser diferentes");
        }
    }

    private Endereco paraEndereco(EnderecoDTO dados) {
        Endereco endereco = new Endereco();
        endereco.setRua(dados.rua());
        endereco.setNumero(dados.numero());
        endereco.setBairro(dados.bairro());
        endereco.setCidade(dados.cidade());
        endereco.setUf(dados.uf());
        endereco.setCep(dados.cep());
        endereco.setComplemento(dados.complemento());
        return endereco;
    }

    private RestauranteRespostaDTO paraResposta(Restaurante restaurante) {
        Endereco endereco = restaurante.getEndereco();
        EnderecoDTO enderecoDTO = new EnderecoDTO(endereco.getRua(), endereco.getNumero(), endereco.getBairro(),
                endereco.getCidade(), endereco.getUf(), endereco.getCep(), endereco.getComplemento());
        return new RestauranteRespostaDTO(restaurante.getId(), restaurante.getNome(), restaurante.getDescricao(),
                restaurante.getTelefone(), enderecoDTO, restaurante.getHorarioAbertura(), restaurante.getHorarioFechamento(),
                restaurante.getAtivo(), restaurante.getGerente().getId());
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

    private void exigirGerenteOuAdministrador(Restaurante restaurante) {
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR
                && (usuario.getPerfil() != PerfilUsuario.GERENTE || !restaurante.getGerente().getId().equals(usuario.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
    }

}
