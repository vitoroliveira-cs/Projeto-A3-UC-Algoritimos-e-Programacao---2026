package br.una.alertavida.exception;

/** Dado válido, mas que viola uma regra do sistema (ex.: instituição não aprovada publicando). */
public final class RegraNegocioException extends AlertaVidaException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
