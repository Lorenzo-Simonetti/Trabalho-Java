package trabalhojava.repository;

import trabalhojava.model.Restaurante;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RestauranteRepository extends JpaRepository<Restaurante, Long> {

    boolean existsByIdAndMesasIsNotEmpty(Long id);

    List<Restaurante> findByAtivoTrue();

    List<Restaurante> findByGerenteId(Long gerenteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Restaurante r where r.id = :id")
    Optional<Restaurante> buscarPorIdComBloqueio(@Param("id") Long id);
}
