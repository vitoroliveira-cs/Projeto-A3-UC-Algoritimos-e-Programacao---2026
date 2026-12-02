package br.una.alertavida.service;

import br.una.alertavida.model.Alerta;
import br.una.alertavida.model.Doador;
import br.una.alertavida.util.Validacao;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Motor de compatibilidade (RF05). Classe sem estado e sem I/O: recebe dados, devolve resultado.
 * Isso a torna fácil de testar e de explicar. LGPD: o cruzamento acontece só aqui, no lado do
 * doador; a instituição nunca recebe lista de doadores nem seus tipos sanguíneos.
 */
public final class MotorCompatibilidade {
    private final Clock clock;

    public MotorCompatibilidade(Clock clock) {
        this.clock = clock;
    }

    /**
     * Um alerta é compatível quando as TRÊS condições são verdadeiras (E lógico):
     * tipo sanguíneo atende, cidade é a mesma e o intervalo desde a última doação foi cumprido.
     * Cada critério fica em seu próprio método da entidade/regra, então o motor só combina.
     */
    public boolean ehCompativel(Doador doador, Alerta alerta) {
        LocalDate hoje = LocalDate.now(clock);
        return doador.getTipoSanguineo().atendeSolicitacao(alerta.tipoSolicitado())
                && Validacao.mesmaCidade(doador.getCidade(), alerta.cidade())
                && doador.podeDoarEm(hoje);
    }

    /** Filtra e ordena (mais recentes primeiro). Não altera a lista original (stream é não destrutivo). */
    public List<Alerta> filtrar(Doador doador, List<Alerta> alertas) {
        return alertas.stream()
                .filter(alerta -> ehCompativel(doador, alerta))
                .sorted(Comparator.comparing(Alerta::dataPublicacao).reversed()
                        .thenComparing(Alerta::id))
                .toList();
    }
}
