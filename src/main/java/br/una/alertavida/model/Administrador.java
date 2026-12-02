package br.una.alertavida.model;

import br.una.alertavida.exception.RegraNegocioException;
import br.una.alertavida.util.Validacao;

/**
 * Ator que aprova ou rejeita instituições (RF03). Ter a decisão dentro desta classe expressa
 * a regra "só o Administrador decide" no próprio modelo, não apenas no menu.
 */
public class Administrador {
    private final String nome;

    public Administrador(String nome) {
        this.nome = Validacao.textoObrigatorio(nome, "Nome do administrador", 3, 100);
    }

    /** Aprova uma instituição pendente, liberando-a para publicar alertas. */
    public void aprovar(Instituicao instituicao) {
        decidir(instituicao, StatusAprovacao.APROVADA);
    }

    /** Rejeita uma instituição pendente (ex.: CNPJ não confere com o canal oficial informado). */
    public void rejeitar(Instituicao instituicao) {
        decidir(instituicao, StatusAprovacao.REJEITADA);
    }

    /** Só decide sobre PENDENTE: impede reverter decisões silenciosamente (rastreabilidade). */
    private void decidir(Instituicao instituicao, StatusAprovacao novoStatus) {
        Validacao.obrigatorio(instituicao, "Instituição");
        if (instituicao.getStatus() != StatusAprovacao.PENDENTE) {
            throw new RegraNegocioException("Instituição já avaliada: " + instituicao.getStatus() + ".");
        }
        instituicao.definirStatus(novoStatus);
    }

    public String getNome() { return nome; }
}
