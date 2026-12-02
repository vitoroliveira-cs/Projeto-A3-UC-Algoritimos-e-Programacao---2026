package br.una.alertavida.exception;

/** Dado de entrada malformado (formato, tamanho, intervalo). */
public final class ValidacaoException extends AlertaVidaException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
