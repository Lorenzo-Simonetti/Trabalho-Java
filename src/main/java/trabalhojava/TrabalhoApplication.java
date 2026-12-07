package trabalhojava;

import trabalhojava.model.PerfilUsuario;
import trabalhojava.model.Usuario;
import trabalhojava.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootApplication
public class TrabalhoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrabalhoApplication.class, args);
    }

    @Bean
    public ApplicationRunner administradorInicial(UsuarioRepository usuarios, PasswordEncoder codificador,
                                                   TransactionTemplate transacao,
                                                   @Value("${ADMIN_EMAIL:}") String email,
                                                   @Value("${ADMIN_SENHA:}") String senha) {
        return argumentos -> transacao.executeWithoutResult(status -> {
            if (email.isBlank() && senha.isBlank()) {
                return;
            }
            if (email.isBlank() || senha.isBlank() || senha.length() < 8 || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException("Credenciais iniciais do administrador inválidas");
            }
            if (usuarios.existsByPerfil(PerfilUsuario.ADMINISTRADOR)) {
                return;
            }
            if (usuarios.existsByEmail(email)) {
                throw new IllegalStateException("O e-mail inicial já pertence a um usuário");
            }
            Usuario usuario = new Usuario();
            usuario.setNome("Administrador");
            usuario.setEmail(email);
            usuario.setSenha(codificador.encode(senha));
            usuario.setTelefone("00000000");
            usuario.setPerfil(PerfilUsuario.ADMINISTRADOR);
            usuarios.save(usuario);
        });
    }
}
