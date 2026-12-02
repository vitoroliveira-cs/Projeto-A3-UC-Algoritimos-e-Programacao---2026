package br.una.alertavida.model;

import br.una.alertavida.exception.RegraNegocioException;
import br.una.alertavida.util.Validacao;

import java.time.LocalDate;

/**
 * Alerta de necessidade de sangue (RF04). Record = imutável: depois de publicado não muda,
 * o que dá integridade e evita alterações indevidas de campanha.
 */
public record Alerta(int id, Instituicao instituicao, String local, TipoSanguineo tipoSolicitado,
                     String linkAgendamento, LocalDate dataPublicacao) {

    /**
     * Invariante de negócio garantida na própria criação: sem instituição APROVADA, o Alerta
     * não existe. Mesmo que um serviço esqueça de checar, o modelo se protege (defesa em profundidade).
     */
    public Alerta {
        Validacao.obrigatorio(instituicao, "Instituição");
        if (!instituicao.isAprovada()) {
            throw new RegraNegocioException("Apenas instituições aprovadas podem publicar alertas.");
        }
        local = Validacao.textoObrigatorio(local, "Local", 3, 150);
        Validacao.obrigatorio(tipoSolicitado, "Tipo sanguíneo solicitado");
        linkAgendamento = Validacao.urlHttps(linkAgendamento, "Link de agendamento");
        Validacao.obrigatorio(dataPublicacao, "Data de publicação");
    }

    /** A cidade do alerta é a da instituição: evita dado duplicado que poderia divergir. */
    public String cidade() {
        return instituicao.getCidade();
    }
}
