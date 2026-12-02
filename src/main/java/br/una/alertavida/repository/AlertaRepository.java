package br.una.alertavida.repository;

import br.una.alertavida.model.Alerta;

import java.util.List;

/** Armazena alertas publicados. */
public class AlertaRepository extends RepositorioMemoria<Alerta> {
    public AlertaRepository() {
        super(Alerta::id);
    }

    /** Alertas de uma instituição, para a tela "meus alertas". */
    public List<Alerta> listarPorInstituicao(int instituicaoId) {
        return listar().stream().filter(a -> a.instituicao().getId() == instituicaoId).toList();
    }
}
