package trabalhojava.repository;

import trabalhojava.model.Reserva;
import trabalhojava.model.SituacaoReserva;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByClienteId(Long clienteId);

    List<Reserva> findByMesaRestauranteGerenteId(Long gerenteId);

    boolean existsByIdAndMesaRestauranteGerenteId(Long id, Long gerenteId);

    boolean existsByMesaIdAndDataAndSituacaoIn(Long mesaId, LocalDate data, Collection<SituacaoReserva> situacoes);

    boolean existsByMesaIdAndDataAndSituacaoInAndIdNot(Long mesaId, LocalDate data, Collection<SituacaoReserva> situacoes, Long id);

    boolean existsByMesaIdAndSituacaoInAndDataGreaterThanEqualAndQuantidadePessoasGreaterThan(
            Long mesaId, Collection<SituacaoReserva> situacoes, LocalDate data, Integer capacidade);

    boolean existsByMesaIdAndDataAndSituacaoInAndQuantidadePessoasGreaterThan(
            Long mesaId, LocalDate data, Collection<SituacaoReserva> situacoes, Integer capacidade);

    @Query("select r.data from Reserva r where r.mesa.restaurante.id = :id and r.situacao in :situacoes and r.data >= :inicio")
    List<LocalDate> buscarDatasAtivasDoRestaurante(@Param("id") Long id, @Param("situacoes") Collection<SituacaoReserva> situacoes,
                                                   @Param("inicio") LocalDate inicio);

    @Query("select r.data from Reserva r where r.mesa.id = :id and r.situacao in :situacoes and r.data >= :inicio")
    List<LocalDate> buscarDatasAtivasDaMesa(@Param("id") Long id, @Param("situacoes") Collection<SituacaoReserva> situacoes,
                                           @Param("inicio") LocalDate inicio);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.id = :id")
    Optional<Reserva> buscarPorIdComBloqueio(@Param("id") Long id);
}
