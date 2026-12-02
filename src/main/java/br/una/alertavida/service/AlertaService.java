package br.una.alertavida.service;

import br.una.alertavida.model.Alerta;
import br.una.alertavida.model.Doador;
import br.una.alertavida.model.Instituicao;
import br.una.alertavida.model.TipoSanguineo;
import br.una.alertavida.repository.AlertaRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Casos de uso de alertas (RF04 e RF05). Une instituição, repositório e motor. */
public class AlertaService {
    private final AlertaRepository repositorio;
    private final InstituicaoService instituicoes;
    private final MotorCompatibilidade motor;
    private final Clock clock;

    public AlertaService(AlertaRepository repositorio, InstituicaoService instituicoes,
                         MotorCompatibilidade motor, Clock clock) {
        this.repositorio = repositorio;
        this.instituicoes = instituicoes;
        this.motor = motor;
        this.clock = clock;
    }

    /**
     * RF04: publica um alerta. A exigência de instituição APROVADA é imposta pelo construtor de
     * Alerta, então não há caminho de código que publique sem aprovação.
     */
    public Alerta publicar(int instituicaoId, String local, TipoSanguineo tipo, String link) {
        Instituicao instituicao = instituicoes.buscar(instituicaoId);
        Alerta alerta = new Alerta(repositorio.proximoId(), instituicao, local, tipo, link, LocalDate.now(clock));
        repositorio.salvar(alerta);
        return alerta;
    }

    /** RF05: devolve ao doador somente os alertas compatíveis com a ficha dele. */
    public List<Alerta> alertasCompativeis(Doador doador) {
        return motor.filtrar(doador, repositorio.listar());
    }

    public List<Alerta> alertasDaInstituicao(int instituicaoId) {
        return repositorio.listarPorInstituicao(instituicaoId);
    }
}
