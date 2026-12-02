package br.una.alertavida.service;

import br.una.alertavida.exception.RegraNegocioException;
import br.una.alertavida.model.Doador;
import br.una.alertavida.model.TipoSanguineo;
import br.una.alertavida.repository.DoadorRepository;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Casos de uso do doador (RF01, RF02). Responsabilidade única: orquestrar entidade + repositório.
 * A validação fica na entidade; a UI não contém regra. Clock injetado permite testar com data fixa.
 */
public class DoadorService {
    private final DoadorRepository repositorio;
    private final Clock clock;

    public DoadorService(DoadorRepository repositorio, Clock clock) {
        this.repositorio = repositorio;
        this.clock = clock;
    }

    /** RF01: cria (validando) e persiste. Se a validação falhar, nada é salvo. */
    public Doador cadastrar(String nome, LocalDate nascimento, String cidade, TipoSanguineo tipo) {
        Doador doador = new Doador(repositorio.proximoId(), nome, nascimento, cidade, tipo, LocalDate.now(clock));
        repositorio.salvar(doador);
        return doador;
    }

    /** Busca ou falha com mensagem clara, em vez de devolver null e causar NullPointerException depois. */
    public Doador buscar(int id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new RegraNegocioException("Doador não encontrado."));
    }

    /** RF02: atualiza a ficha. A entidade valida; o serviço só localiza e delega. */
    public void atualizarFicha(int id, String nome, String cidade, TipoSanguineo tipo) {
        buscar(id).atualizarFicha(nome, cidade, tipo);
    }

    /** RF02: registra a data da última doação. */
    public void registrarUltimaDoacao(int id, LocalDate data) {
        buscar(id).registrarUltimaDoacao(data, LocalDate.now(clock));
    }
}
