package br.una.alertavida.model;

import br.una.alertavida.util.Validacao;

/**
 * Entidade Instituicao (RF03). Nasce sempre PENDENTE. O status só muda por um método
 * package-private, chamado apenas pelo Administrador: nenhuma outra camada consegue se auto-aprovar.
 */
public class Instituicao {
    private final int id;
    private final String nome;
    private final Cnpj cnpj;
    private final TipoInstituicao tipo;
    private final String cidade;
    private final String canalOficial;
    private StatusAprovacao status = StatusAprovacao.PENDENTE;

    /** Valida os dados; o CNPJ já chega validado porque o tipo Cnpj garante a própria validade. */
    public Instituicao(int id, String nome, Cnpj cnpj, TipoInstituicao tipo,
                       String cidade, String canalOficial) {
        this.id = id;
        this.nome = Validacao.textoObrigatorio(nome, "Nome da instituição", 3, 120);
        this.cnpj = Validacao.obrigatorio(cnpj, "CNPJ");
        this.tipo = Validacao.obrigatorio(tipo, "Tipo da instituição");
        this.cidade = Validacao.textoObrigatorio(cidade, "Cidade", 2, 60);
        this.canalOficial = Validacao.textoObrigatorio(canalOficial, "Canal oficial", 5, 150);
    }

    /** Visibilidade de pacote: só classes de "br.una.alertavida.model" (Administrador) alteram o status. */
    void definirStatus(StatusAprovacao novoStatus) {
        this.status = novoStatus;
    }

    /** Pergunta de negócio com nome expressivo, em vez de comparar enum espalhado pelo código. */
    public boolean isAprovada() {
        return status == StatusAprovacao.APROVADA;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public Cnpj getCnpj() { return cnpj; }
    public TipoInstituicao getTipo() { return tipo; }
    public String getCidade() { return cidade; }
    public String getCanalOficial() { return canalOficial; }
    public StatusAprovacao getStatus() { return status; }

    @Override
    public String toString() {
        return nome + " [" + tipo + ", " + cidade + ", " + status + "]";
    }
}
