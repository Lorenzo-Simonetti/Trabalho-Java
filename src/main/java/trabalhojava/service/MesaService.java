package trabalhojava.service;

import trabalhojava.dto.MesaDTO;
import trabalhojava.dto.MesaRespostaDTO;
import trabalhojava.model.Mesa;
import trabalhojava.model.Restaurante;
import trabalhojava.model.PerfilUsuario;
import trabalhojava.model.Usuario;
import trabalhojava.repository.MesaRepository;
import trabalhojava.repository.RestauranteRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MesaService {

    private final MesaRepository mesaRepository;
    private final RestauranteRepository restauranteRepository;
    private final ReservaService reservaService;

    public MesaService(MesaRepository mesaRepository, RestauranteRepository restauranteRepository,
                       ReservaService reservaService) {
        this.mesaRepository = mesaRepository;
        this.restauranteRepository = restauranteRepository;
        this.reservaService = reservaService;
    }

    @Transactional
    public MesaRespostaDTO cadastrar(MesaDTO dados) {
        Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(dados.restauranteId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        exigirGerenteOuAdministrador(restaurante);
        int numero = dados.numero();
        if (mesaRepository.existsByRestauranteIdAndNumero(restaurante.getId(), numero)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Número de mesa já cadastrado neste restaurante");
        }
        Mesa mesa = new Mesa();
        mesa.setNumero(numero);
        mesa.setCapacidade(dados.capacidade());
        mesa.setRestaurante(restaurante);
        return paraResposta(mesaRepository.save(mesa));
    }

    @Transactional(readOnly = true)
    public List<MesaRespostaDTO> listar() {
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.GERENTE && usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
        List<Mesa> mesas;
        if (usuario.getPerfil() == PerfilUsuario.GERENTE) {
            mesas = mesaRepository.findByRestauranteGerenteId(usuario.getId());
        } else {
            mesas = mesaRepository.findAll();
        }
        List<MesaRespostaDTO> resposta = new ArrayList<>();
        for (Mesa mesa : mesas) {
            resposta.add(paraResposta(mesa));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public MesaRespostaDTO buscar(Long id) {
        Mesa mesa = buscarMesa(id);
        exigirGerenteOuAdministrador(mesa.getRestaurante());
        return paraResposta(mesa);
    }

    @Transactional(readOnly = true)
    public List<MesaRespostaDTO> listarPorRestaurante(Long restauranteId) {
        Restaurante restaurante = buscarRestaurante(restauranteId);
        exigirGerenteOuAdministrador(restaurante);
        List<MesaRespostaDTO> resposta = new ArrayList<>();
        for (Mesa mesa : mesaRepository.findByRestauranteId(restauranteId)) {
            resposta.add(paraResposta(mesa));
        }
        return resposta;
    }

    @Transactional
    public MesaRespostaDTO atualizar(Long id, MesaDTO dados) {
        Long restauranteId = mesaRepository.buscarRestauranteId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(restauranteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        exigirGerenteOuAdministrador(restaurante);
        Mesa mesa = mesaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        if (!mesa.getRestaurante().getId().equals(dados.restauranteId())) {
            buscarRestaurante(dados.restauranteId());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é permitido transferir a mesa para outro restaurante");
        }
        int numero = dados.numero();
        if (mesaRepository.existsByRestauranteIdAndNumeroAndIdNot(dados.restauranteId(), numero, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Número de mesa já cadastrado neste restaurante");
        }
        int capacidade = dados.capacidade();
        if (capacidade < mesa.getCapacidade() && reservaService.possuiReservaIncompativel(mesa, capacidade)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Capacidade incompatível com reservas atuais ou futuras");
        }
        if (Boolean.FALSE.equals(dados.ativo()) && Boolean.TRUE.equals(mesa.getAtivo())
                && reservaService.possuiReservasNaoEncerradas(mesa)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mesa possui reservas com noites não encerradas");
        }
        mesa.setNumero(numero);
        mesa.setCapacidade(capacidade);
        if (dados.ativo() != null) {
            mesa.setAtivo(dados.ativo());
        }
        return paraResposta(mesaRepository.save(mesa));
    }

    @Transactional
    public void excluir(Long id) {
        Long restauranteId = mesaRepository.buscarRestauranteId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(restauranteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        exigirGerenteOuAdministrador(restaurante);
        Mesa mesa = mesaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        if (mesaRepository.existsByIdAndReservasIsNotEmpty(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mesa possui histórico de reservas");
        }
        mesaRepository.delete(mesa);
    }

    private Mesa buscarMesa(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
    }

    private Restaurante buscarRestaurante(Long id) {
        return restauranteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
    }

    private MesaRespostaDTO paraResposta(Mesa mesa) {
        return new MesaRespostaDTO(mesa.getId(), mesa.getNumero(), mesa.getCapacidade(), mesa.getAtivo(),
                mesa.getRestaurante().getId());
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
