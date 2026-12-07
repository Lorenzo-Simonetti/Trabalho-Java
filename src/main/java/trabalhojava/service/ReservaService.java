package trabalhojava.service;

import trabalhojava.dto.MesaRespostaDTO;
import trabalhojava.dto.ReservaAtualizacaoDTO;
import trabalhojava.dto.ReservaCadastroDTO;
import trabalhojava.dto.ReservaRespostaDTO;
import trabalhojava.model.Mesa;
import trabalhojava.model.PerfilUsuario;
import trabalhojava.model.Reserva;
import trabalhojava.model.Restaurante;
import trabalhojava.model.SituacaoReserva;
import trabalhojava.model.Usuario;
import trabalhojava.repository.MesaRepository;
import trabalhojava.repository.ReservaRepository;
import trabalhojava.repository.RestauranteRepository;
import trabalhojava.repository.UsuarioRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaService {

    private static final List<SituacaoReserva> ATIVAS = List.of(SituacaoReserva.PENDENTE, SituacaoReserva.CONFIRMADA);

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MesaRepository mesaRepository;
    private final RestauranteRepository restauranteRepository;
    private final Clock relogio;

    public ReservaService(ReservaRepository reservaRepository, UsuarioRepository usuarioRepository,
                          MesaRepository mesaRepository, RestauranteRepository restauranteRepository, Clock relogio) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.mesaRepository = mesaRepository;
        this.restauranteRepository = restauranteRepository;
        this.relogio = relogio;
    }

    @Transactional
    public ReservaRespostaDTO cadastrar(ReservaCadastroDTO dados) {
        Usuario autenticado = exigirAutenticado();
        if (autenticado.getPerfil() != PerfilUsuario.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Apenas clientes podem criar reservas");
        }
        Usuario cliente = buscarCliente(autenticado.getId());
        Mesa mesa = buscarMesaComBloqueio(dados.mesaId());
        int quantidade = dados.quantidadePessoas();
        validarReserva(mesa, dados.data(), quantidade);
        if (reservaRepository.existsByMesaIdAndDataAndSituacaoIn(mesa.getId(), dados.data(), ATIVAS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mesa já reservada para esta data");
        }
        Reserva reserva = new Reserva();
        reserva.setCliente(cliente);
        reserva.setMesa(mesa);
        reserva.setData(dados.data());
        reserva.setQuantidadePessoas(quantidade);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaRespostaDTO> listar() {
        Usuario usuario = exigirAutenticado();
        List<Reserva> reservas;
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE) {
            reservas = reservaRepository.findByClienteId(usuario.getId());
        } else if (usuario.getPerfil() == PerfilUsuario.GERENTE) {
            reservas = reservaRepository.findByMesaRestauranteGerenteId(usuario.getId());
        } else {
            reservas = reservaRepository.findAll();
        }
        List<ReservaRespostaDTO> resposta = new ArrayList<>();
        for (Reserva reserva : reservas) {
            resposta.add(paraResposta(reserva));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public ReservaRespostaDTO buscar(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada"));
        exigirAcessoParaConsulta(reserva);
        return paraResposta(reserva);
    }

    @Transactional
    public ReservaRespostaDTO atualizar(Long id, ReservaAtualizacaoDTO dados) {
        Reserva reserva = buscarReservaComBloqueio(id);
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.CLIENTE || !reserva.getCliente().getId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
        if (reserva.getSituacao() != SituacaoReserva.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente reservas pendentes podem ser alteradas");
        }
        if (!reserva.getCliente().getId().equals(dados.clienteId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é permitido alterar o cliente da reserva");
        }
        buscarCliente(dados.clienteId());
        Mesa mesa = buscarMesaComBloqueio(dados.mesaId());
        int quantidade = dados.quantidadePessoas();
        validarReserva(mesa, dados.data(), quantidade);
        if (reservaRepository.existsByMesaIdAndDataAndSituacaoInAndIdNot(mesa.getId(), dados.data(), ATIVAS, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mesa já reservada para esta data");
        }
        reserva.setMesa(mesa);
        reserva.setData(dados.data());
        reserva.setQuantidadePessoas(quantidade);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional
    public void excluir(Long id) {
        Reserva reserva = buscarReservaComBloqueio(id);
        exigirAcessoParaGerenciar(reserva);
        reservaRepository.delete(reserva);
    }

    @Transactional
    public ReservaRespostaDTO confirmar(Long id) {
        Reserva reserva = buscarReservaComBloqueio(id);
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.ADMINISTRADOR
                && (usuario.getPerfil() != PerfilUsuario.GERENTE
                || !reservaRepository.existsByIdAndMesaRestauranteGerenteId(id, usuario.getId()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
        if (reserva.getSituacao() != SituacaoReserva.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente reservas pendentes podem ser confirmadas");
        }
        buscarCliente(reserva.getCliente().getId());
        Mesa mesa = buscarMesaComBloqueio(reserva.getMesa().getId());
        exigirGerenteOuAdministrador(mesa.getRestaurante());
        validarEstado(mesa, reserva.getQuantidadePessoas());
        if (!LocalDateTime.now(relogio).isBefore(fechamentoDaNoite(mesa.getRestaurante(), reserva.getData()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A noite reservada já terminou");
        }
        reserva.setSituacao(SituacaoReserva.CONFIRMADA);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaRespostaDTO rejeitar(Long id) {
        Reserva reserva = buscarReservaComBloqueio(id);
        exigirAcessoParaGerenciar(reserva);
        if (reserva.getSituacao() != SituacaoReserva.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente reservas pendentes podem ser rejeitadas");
        }
        reserva.setSituacao(SituacaoReserva.REJEITADA);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaRespostaDTO cancelar(Long id) {
        Reserva reserva = buscarReservaComBloqueio(id);
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() != PerfilUsuario.CLIENTE || !reserva.getCliente().getId().equals(usuario.getId())) {
            exigirAcessoParaGerenciar(reserva);
        }
        if (!ATIVAS.contains(reserva.getSituacao())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente reservas pendentes ou confirmadas podem ser canceladas");
        }
        reserva.setSituacao(SituacaoReserva.CANCELADA);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional
    public ReservaRespostaDTO concluir(Long id) {
        Reserva reserva = buscarReservaComBloqueio(id);
        Long restauranteId = mesaRepository.buscarRestauranteId(reserva.getMesa().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(restauranteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        exigirGerenteOuAdministrador(restaurante);
        if (reserva.getSituacao() != SituacaoReserva.CONFIRMADA) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente reservas confirmadas podem ser concluídas");
        }
        LocalDateTime fechamento = fechamentoDaNoite(restaurante, reserva.getData());
        if (LocalDateTime.now(relogio).isBefore(fechamento)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A noite reservada ainda não terminou");
        }
        reserva.setSituacao(SituacaoReserva.CONCLUIDA);
        return paraResposta(reservaRepository.save(reserva));
    }

    @Transactional(readOnly = true)
    public List<MesaRespostaDTO> listarDisponiveis(Long restauranteId, LocalDate data, Integer quantidadePessoas) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        if (!Boolean.TRUE.equals(restaurante.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Restaurante inativo");
        }
        if (quantidadePessoas == null || quantidadePessoas <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantidade de pessoas deve ser maior que zero");
        }
        validarData(restaurante, data);
        List<MesaRespostaDTO> resposta = new ArrayList<>();
        for (Mesa mesa : mesaRepository.buscarDisponiveis(restauranteId, data, quantidadePessoas, ATIVAS)) {
            resposta.add(new MesaRespostaDTO(mesa.getId(), mesa.getNumero(), mesa.getCapacidade(),
                    mesa.getAtivo(), mesa.getRestaurante().getId()));
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public boolean possuiReservasNaoEncerradas(Restaurante restaurante) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        List<LocalDate> datas = reservaRepository.buscarDatasAtivasDoRestaurante(
                restaurante.getId(), ATIVAS, agora.toLocalDate().minusDays(1));
        for (LocalDate data : datas) {
            if (agora.isBefore(fechamentoDaNoite(restaurante, data))) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public boolean possuiReservasNaoEncerradas(Mesa mesa) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        List<LocalDate> datas = reservaRepository.buscarDatasAtivasDaMesa(
                mesa.getId(), ATIVAS, agora.toLocalDate().minusDays(1));
        for (LocalDate data : datas) {
            if (agora.isBefore(fechamentoDaNoite(mesa.getRestaurante(), data))) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public boolean possuiReservaIncompativel(Mesa mesa, int capacidade) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        LocalDate hoje = agora.toLocalDate();
        if (reservaRepository.existsByMesaIdAndSituacaoInAndDataGreaterThanEqualAndQuantidadePessoasGreaterThan(
                mesa.getId(), ATIVAS, hoje, capacidade)) {
            return true;
        }
        LocalDate ontem = hoje.minusDays(1);
        return reservaRepository.existsByMesaIdAndDataAndSituacaoInAndQuantidadePessoasGreaterThan(
                mesa.getId(), ontem, ATIVAS, capacidade)
                && agora.isBefore(fechamentoDaNoite(mesa.getRestaurante(), ontem));
    }

    private Reserva buscarReservaComBloqueio(Long id) {
        return reservaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva não encontrada"));
    }

    private void exigirAcessoParaConsulta(Reserva reserva) {
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
            return;
        }
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE
                && reserva.getCliente().getId().equals(usuario.getId())) {
            return;
        }
        if (usuario.getPerfil() == PerfilUsuario.GERENTE) {
            exigirGerenteOuAdministrador(reserva.getMesa().getRestaurante());
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
    }

    private void exigirAcessoParaGerenciar(Reserva reserva) {
        Usuario usuario = exigirAutenticado();
        if (usuario.getPerfil() == PerfilUsuario.ADMINISTRADOR) {
            return;
        }
        if (usuario.getPerfil() == PerfilUsuario.GERENTE) {
            Long restauranteId = mesaRepository.buscarRestauranteId(reserva.getMesa().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
            Restaurante restaurante = restauranteRepository.buscarPorIdComBloqueio(restauranteId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
            exigirGerenteOuAdministrador(restaurante);
            return;
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
    }

    private Usuario buscarCliente(Long id) {
        Usuario cliente = usuarioRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado"));
        if (!Boolean.TRUE.equals(cliente.getAtivo()) || cliente.getPerfil() != PerfilUsuario.CLIENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O usuário deve ser um cliente ativo");
        }
        return cliente;
    }

    private Mesa buscarMesaComBloqueio(Long id) {
        Long restauranteId = mesaRepository.buscarRestauranteId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
        restauranteRepository.buscarPorIdComBloqueio(restauranteId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));
        return mesaRepository.buscarPorIdComBloqueio(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesa não encontrada"));
    }

    private void validarReserva(Mesa mesa, LocalDate data, int quantidade) {
        validarEstado(mesa, quantidade);
        validarData(mesa.getRestaurante(), data);
    }

    private void validarEstado(Mesa mesa, int quantidade) {
        if (!Boolean.TRUE.equals(mesa.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mesa inativa");
        }
        Restaurante restaurante = mesa.getRestaurante();
        if (!Boolean.TRUE.equals(restaurante.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Restaurante inativo");
        }
        if (quantidade > mesa.getCapacidade()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Quantidade de pessoas excede a capacidade da mesa");
        }
    }

    private void validarData(Restaurante restaurante, LocalDate data) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        if (data == null || data.isBefore(agora.toLocalDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data não pode ser passada");
        }
        if (!agora.isBefore(fechamentoDaNoite(restaurante, data))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O funcionamento do restaurante para esta data já terminou");
        }
    }

    private LocalDateTime fechamentoDaNoite(Restaurante restaurante, LocalDate data) {
        if (restaurante.getHorarioAbertura().equals(restaurante.getHorarioFechamento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horários iguais de abertura e fechamento são inválidos para reservas");
        }
        LocalDate dataFechamento = restaurante.getHorarioFechamento().isBefore(restaurante.getHorarioAbertura())
                ? data.plusDays(1) : data;
        return dataFechamento.atTime(restaurante.getHorarioFechamento());
    }

    private ReservaRespostaDTO paraResposta(Reserva reserva) {
        return new ReservaRespostaDTO(reserva.getId(), reserva.getCliente().getId(), reserva.getMesa().getId(),
                reserva.getData(), reserva.getQuantidadePessoas(), reserva.getSituacao());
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
