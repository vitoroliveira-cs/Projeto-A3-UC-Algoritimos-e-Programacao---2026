package br.una.alertavida.service;

import br.una.alertavida.exception.RegraNegocioException;
import br.una.alertavida.model.Administrador;
import br.una.alertavida.model.Cnpj;
import br.una.alertavida.model.Instituicao;
import br.una.alertavida.model.StatusAprovacao;
import br.una.alertavida.model.TipoInstituicao;
import br.una.alertavida.repository.InstituicaoRepository;

import java.util.List;

/** Casos de uso de instituição (RF03) e da moderação feita pelo Administrador. */
public class InstituicaoService {
    private final InstituicaoRepository repositorio;

    public InstituicaoService(InstituicaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * RF03: valida o CNPJ (via tipo Cnpj), bloqueia duplicidade e salva como PENDENTE.
     * Duplicidade evita que uma instituição rejeitada tente de novo com outro cadastro.
     */
    public Instituicao cadastrar(String nome, String cnpjTexto, TipoInstituicao tipo,
                                 String cidade, String canalOficial) {
        Cnpj cnpj = new Cnpj(cnpjTexto);
        if (repositorio.buscarPorCnpj(cnpj).isPresent()) {
            throw new RegraNegocioException("Já existe cadastro para este CNPJ.");
        }
        Instituicao instituicao = new Instituicao(repositorio.proximoId(), nome, cnpj, tipo, cidade, canalOficial);
        repositorio.salvar(instituicao);
        return instituicao;
    }

    /** Identifica a instituição que "entra" no sistema pelo CNPJ. */
    public Instituicao buscarPorCnpj(String cnpjTexto) {
        return repositorio.buscarPorCnpj(new Cnpj(cnpjTexto))
                .orElseThrow(() -> new RegraNegocioException("Instituição não encontrada."));
    }

    public Instituicao buscar(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Instituição não encontrada."));
    }

    public List<Instituicao> listarPendentes() {
        return repositorio.listarPorStatus(StatusAprovacao.PENDENTE);
    }

    public List<Instituicao> listarTodas() {
        return repositorio.listar();
    }

    /** O serviço recebe o Administrador como parâmetro: deixa explícito quem executa a ação. */
    public void aprovar(Administrador admin, int instituicaoId) {
        admin.aprovar(buscar(instituicaoId));
    }

    public void rejeitar(Administrador admin, int instituicaoId) {
        admin.rejeitar(buscar(instituicaoId));
    }
}
