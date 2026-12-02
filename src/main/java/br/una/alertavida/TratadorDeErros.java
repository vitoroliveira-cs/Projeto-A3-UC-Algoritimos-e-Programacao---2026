package br.una.alertavida;

import br.una.alertavida.exception.RegraNegocioException;
import br.una.alertavida.exception.ValidacaoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/**
 * Traduz exceções em respostas HTTP com {"erro": "mensagem"}, o formato que o JavaScript espera.
 * Sem isto, um dado inválido viraria "erro 500" e travaria a tela.
 */
@RestControllerAdvice
public class TratadorDeErros {

    /** Dado malformado (nome curto, CNPJ inválido...): 400. */
    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<Map<String, String>> validacao(ValidacaoException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }

    /** Regra violada (não aprovada, não encontrado, duplicado): 409. */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, String>> regra(RegraNegocioException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", e.getMessage()));
    }

    /** JSON quebrado ou data em formato inesperado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> corpoInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", "Dados enviados em formato inválido. Confira datas e campos."));
    }

    /** ID não numérico na URL (ex.: /api/doadores/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", "Parâmetro inválido na URL."));
    }
}
