package br.una.alertavida.repository;

import br.una.alertavida.model.Cnpj;
import br.una.alertavida.model.Instituicao;
import br.una.alertavida.model.StatusAprovacao;

import java.util.List;
import java.util.Optional;

/** Armazena instituições e oferece as buscas que o negócio precisa (por CNPJ e por status). */
public class InstituicaoRepository extends RepositorioMemoria<Instituicao> {
    public InstituicaoRepository() {
        super(Instituicao::getId);
    }

    /** CNPJ é a identidade real da instituição: serve de "login" e impede cadastro duplicado. */
    public Optional<Instituicao> buscarPorCnpj(Cnpj cnpj) {
        return listar().stream().filter(i -> i.getCnpj().equals(cnpj)).findFirst();
    }

    public List<Instituicao> listarPorStatus(StatusAprovacao status) {
        return listar().stream().filter(i -> i.getStatus() == status).toList();
    }
}
