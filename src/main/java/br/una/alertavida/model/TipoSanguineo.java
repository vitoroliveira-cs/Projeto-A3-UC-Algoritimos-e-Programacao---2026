package br.una.alertavida.model;

import br.una.alertavida.exception.ValidacaoException;

/**
 * Os 8 tipos ABO/Rh como enum: o conjunto é fechado, então o compilador impede valores
 * inválidos. LGPD: tipo sanguíneo é dado de saúde (sensível) — por isso nunca aparece em toString()
 * de entidades que o contêm (o rótulo só é exibido ao próprio doador).
 */
public enum TipoSanguineo {
    A_POSITIVO("A+"), A_NEGATIVO("A-"),
    B_POSITIVO("B+"), B_NEGATIVO("B-"),
    AB_POSITIVO("AB+"), AB_NEGATIVO("AB-"),
    O_POSITIVO("O+"), O_NEGATIVO("O-");

    private final String rotulo;

    TipoSanguineo(String rotulo) {
        this.rotulo = rotulo;
    }

    public String rotulo() {
        return rotulo;
    }

    /** Converte o texto digitado ("o+", " AB- ") no enum; erro explícito se não existir. */
    public static TipoSanguineo deRotulo(String texto) {
        String entrada = texto == null ? "" : texto.strip().toUpperCase();
        for (TipoSanguineo tipo : values()) {
            if (tipo.rotulo.equals(entrada)) {
                return tipo;
            }
        }
        throw new ValidacaoException("Tipo sanguíneo inválido. Use A+, A-, B+, B-, AB+, AB-, O+ ou O-.");
    }

    /**
     * Regra de compatibilidade do RF05: o alerta pede um tipo específico, então o doador só é
     * relevante se for do mesmo tipo. Isolar a regra aqui permite estendê-la depois
     * (ex.: O- doa para todos) sem alterar o motor de compatibilidade.
     */
    public boolean atendeSolicitacao(TipoSanguineo solicitado) {
        return this == solicitado;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
