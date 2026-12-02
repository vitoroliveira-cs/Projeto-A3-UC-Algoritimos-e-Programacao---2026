package br.una.alertavida.model;

/** Tipos aceitos pelo escopo da Sprint 1. */
public enum TipoInstituicao {
    HEMOCENTRO("Hemocentro"),
    HOSPITAL("Hospital com hemoterapia");

    private final String rotulo;

    TipoInstituicao(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
