package trabalhojava.seguranca;

import trabalhojava.model.Usuario;
import trabalhojava.service.AutenticacaoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtFiltro extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AutenticacaoService autenticacaoService;
    private final AuthenticationEntryPoint respostaSeguranca;

    public JwtFiltro(JwtService jwtService, AutenticacaoService autenticacaoService, AuthenticationEntryPoint respostaSeguranca) {
        this.jwtService = jwtService;
        this.autenticacaoService = autenticacaoService;
        this.respostaSeguranca = respostaSeguranca;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        String autorizacao = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        if (autorizacao != null) {
            try {
                if (!autorizacao.startsWith("Bearer ") || autorizacao.length() <= 7) {
                    throw new JwtException("Token inválido");
                }
                Long id = jwtService.validar(autorizacao.substring(7));
                Usuario usuario = autenticacaoService.carregarPorId(id);
                if (!usuario.isEnabled()) {
                    throw new JwtException("Usuário inativo");
                }
                var autenticacao = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(autenticacao);
            } catch (JwtException | UsernameNotFoundException excecao) {
                SecurityContextHolder.clearContext();
                respostaSeguranca.commence(requisicao, resposta, new BadCredentialsException("Token inválido"));
                return;
            }
        }
        cadeia.doFilter(requisicao, resposta);
    }
}
