package trabalhojava.repository;

import trabalhojava.model.Usuario;
import trabalhojava.model.PerfilUsuario;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    Optional<Usuario> findByEmail(String email);

    boolean existsByPerfil(PerfilUsuario perfil);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByIdAndRestaurantesIsNotEmpty(Long id);

    boolean existsByIdAndReservasIsNotEmpty(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from Usuario u where u.id = :id")
    Optional<Usuario> buscarPorIdComBloqueio(@Param("id") Long id);
}
