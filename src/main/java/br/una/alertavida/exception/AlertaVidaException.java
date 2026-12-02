package br.una.alertavida.exception;

/**
 * Raiz das exceções do domínio. É "sealed" para que o compilador conheça todos os
 * tipos possíveis: a camada de UI captura uma única raiz e nunca deixa o programa
 * "travar" por entrada inválida (critério de avaliação da A3).
 * Unchecked (RuntimeException) porque o erro é do usuário/regra, não de infraestrutura.
 */
public sealed class AlertaVidaException extends RuntimeException
        permits ValidacaoException, RegraNegocioException {
    protected AlertaVidaException(String mensagem) {
        super(mensagem);
    }
}
