package trabalhojava.seguranca;

import trabalhojava.exception.TratadorExcecoes.ErroResposta;
import trabalhojava.service.AutenticacaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class SegurancaConfig {

    private final ObjectMapper objectMapper;

    public SegurancaConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private void responder(HttpServletResponse resposta, int status, String mensagem) throws IOException {
        resposta.setStatus(status);
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        resposta.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(resposta.getOutputStream(), new ErroResposta(status, mensagem));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracao) throws Exception {
        return configuracao.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
                                                   AutenticacaoService detalhes) throws Exception {
        AuthenticationEntryPoint resposta = (requisicao, retorno, excecao) ->
                responder(retorno, 401, "Autenticação inválida ou necessária");
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erros -> erros.authenticationEntryPoint(resposta)
                        .accessDeniedHandler((requisicao, retorno, excecao) -> responder(retorno, 403, "Acesso negado")))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.POST, "/login", "/usuarios/cadastro").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.GET, "/restaurantes", "/restaurantes/*", "/restaurantes/*/mesas/disponiveis").permitAll()
                        .requestMatchers(HttpMethod.GET, "/usuarios").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/usuarios").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/usuarios/*").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/usuarios/*/desativar").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/usuarios/*").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/usuarios/*").authenticated()
                        .requestMatchers(HttpMethod.POST, "/restaurantes").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PUT, "/restaurantes/*").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/restaurantes/*").hasRole("ADMINISTRADOR")
                        .requestMatchers(HttpMethod.GET, "/restaurantes/*/mesas").hasAnyRole("GERENTE", "ADMINISTRADOR")
                        .requestMatchers("/mesas", "/mesas/**").hasAnyRole("GERENTE", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/reservas").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.PUT, "/reservas/*").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/reservas", "/reservas/*").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/reservas/*/cancelar").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/reservas/*/confirmar", "/reservas/*/rejeitar", "/reservas/*/concluir")
                        .hasAnyRole("GERENTE", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.DELETE, "/reservas/*").hasAnyRole("GERENTE", "ADMINISTRADOR")
                        .anyRequest().denyAll())
                .addFilterBefore(new JwtFiltro(jwtService, detalhes, resposta), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
