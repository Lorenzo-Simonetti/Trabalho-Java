package trabalhojava.repository;

import trabalhojava.model.Mesa;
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

public interface MesaRepository extends JpaRepository<Mesa, Long> {

    boolean existsByRestauranteIdAndNumero(Long restauranteId, Integer numero);

    boolean existsByRestauranteIdAndNumeroAndIdNot(Long restauranteId, Integer numero, Long id);

    boolean existsByIdAndReservasIsNotEmpty(Long id);

    List<Mesa> findByRestauranteId(Long restauranteId);

    List<Mesa> findByRestauranteGerenteId(Long gerenteId);

    @Query("select m.restaurante.id from Mesa m where m.id = :id")
    Optional<Long> buscarRestauranteId(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Mesa m where m.id = :id")
    Optional<Mesa> buscarPorIdComBloqueio(@Param("id") Long id);

    @Query("select m from Mesa m where m.restaurante.id = :restauranteId and m.ativo = true "
            + "and m.capacidade >= :quantidade and not exists "
            + "(select r.id from Reserva r where r.mesa = m and r.data = :data and r.situacao in :situacoes)")
    List<Mesa> buscarDisponiveis(@Param("restauranteId") Long restauranteId, @Param("data") LocalDate data,
                                  @Param("quantidade") Integer quantidade, @Param("situacoes") Collection<SituacaoReserva> situacoes);
}
