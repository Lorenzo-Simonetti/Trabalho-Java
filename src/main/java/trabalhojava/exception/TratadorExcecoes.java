package trabalhojava.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class TratadorExcecoes {

    @Schema(description = "Informações sobre um erro na requisição")
    public record ErroResposta(
            @Schema(description = "Código HTTP") int status,
            @Schema(description = "Descrição do erro") String mensagem
    ) {
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErroResposta> tratarStatus(ResponseStatusException excecao) {
        int status = excecao.getStatusCode().value();
        return ResponseEntity.status(status).body(new ErroResposta(status, excecao.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException excecao) {
        Set<String> mensagens = new TreeSet<>();
        for (var erro : excecao.getBindingResult().getFieldErrors()) {
            mensagens.add(erro.getField() + ": " + erro.getDefaultMessage());
        }
        String mensagem = String.join("; ", mensagens);
        return ResponseEntity.badRequest().body(new ErroResposta(HttpStatus.BAD_REQUEST.value(), mensagem));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErroResposta> tratarRequisicaoInvalida(Exception excecao) {
        return ResponseEntity.badRequest().body(new ErroResposta(HttpStatus.BAD_REQUEST.value(), "Requisição inválida"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarConflito(DataIntegrityViolationException excecao) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroResposta(HttpStatus.CONFLICT.value(), "Conflito com os dados existentes"));
    }
}
