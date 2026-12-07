package trabalhojava.seguranca;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public static final long VALIDADE_SEGUNDOS = 24 * 60 * 60;

    private final JwtEncoder codificador;
    private final NimbusJwtDecoder decodificador;
    private final Clock relogio;

    public JwtService(@Value("${JWT_SECRET}") String segredo, Clock relogio) {
        byte[] bytes;
        try {
            bytes = Base64.getDecoder().decode(segredo);
        } catch (IllegalArgumentException excecao) {
            throw new IllegalStateException("JWT_SECRET deve estar em Base64", excecao);
        }
        if (bytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET deve conter ao menos 32 bytes");
        }
        SecretKey chave = new SecretKeySpec(bytes, "HmacSHA256");
        this.codificador = new NimbusJwtEncoder(new ImmutableSecret<>(chave));
        this.decodificador = NimbusJwtDecoder.withSecretKey(chave).macAlgorithm(MacAlgorithm.HS256).build();
        this.decodificador.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ZERO), new JwtIssuerValidator("trabalho-poow2")));
        this.relogio = relogio;
    }

    public String gerar(Long usuarioId) {
        Instant agora = relogio.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("trabalho-poow2").subject(usuarioId.toString())
                .issuedAt(agora).expiresAt(agora.plusSeconds(VALIDADE_SEGUNDOS)).build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
    }

    public Long validar(String token) {
        Jwt jwt = decodificador.decode(token);
        if (jwt.getExpiresAt() == null || !jwt.getExpiresAt().isAfter(relogio.instant())) {
            throw new JwtException("Token expirado ou sem validade");
        }
        try {
            long id = Long.parseLong(jwt.getSubject());
            if (id <= 0) {
                throw new JwtException("Token inválido");
            }
            return id;
        } catch (NumberFormatException | NullPointerException excecao) {
            throw new JwtException("Token inválido", excecao);
        }
    }
}
