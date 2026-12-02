package br.una.alertavida;

import br.una.alertavida.model.Doador;
import br.una.alertavida.model.RegrasDoacao;
import br.una.alertavida.model.TipoSanguineo;
import br.una.alertavida.service.AlertaService;
import br.una.alertavida.service.DoadorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * API do perfil Doador (RF01, RF02, RF05). Só traduz HTTP para chamadas de serviço:
 * nenhuma regra de negócio mora aqui. DTOs (records) definem o que entra e sai.
 */
@RestController
@RequestMapping("/api/doadores")
public class DoadorController {

    public record NovoDoador(String nome, LocalDate dataNascimento, String cidade, String tipoSanguineo) {}
    public record AtualizacaoFicha(String nome, String cidade, String tipoSanguineo) {}
    public record UltimaDoacao(LocalDate data) {}
    public record DoadorResposta(int id, String nome) {}
    public record FichaResposta(int id, String nome, LocalDate dataNascimento, String cidade,
                                String tipoSanguineo, LocalDate ultimaDoacao,
                                boolean podeDoarHoje, LocalDate proximaDataPermitida) {}
    public record AlertaResposta(int id, String instituicao, String local, String tipo,
                                 String link, LocalDate publicadoEm) {}

    private final DoadorService doadores;
    private final AlertaService alertas;
    private final Clock clock;

    public DoadorController(DoadorService doadores, AlertaService alertas, Clock clock) {
        this.doadores = doadores;
        this.alertas = alertas;
        this.clock = clock;
    }

    /** RF01: cadastro com validação feita pelo domínio. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoadorResposta cadastrar(@RequestBody NovoDoador n) {
        Doador d = doadores.cadastrar(n.nome(), n.dataNascimento(), n.cidade(),
                TipoSanguineo.deRotulo(n.tipoSanguineo()));
        return new DoadorResposta(d.getId(), d.getNome());
    }

    /** Ficha do próprio doador (usada no "login" por ID e para atualizar a tela). */
    @GetMapping("/{id}")
    public FichaResposta ficha(@PathVariable int id) {
        return paraFicha(doadores.buscar(id));
    }

    /** RF02: atualiza nome, cidade e tipo sanguíneo. */
    @PutMapping("/{id}")
    public FichaResposta atualizarFicha(@PathVariable int id, @RequestBody AtualizacaoFicha a) {
        doadores.atualizarFicha(id, a.nome(), a.cidade(), TipoSanguineo.deRotulo(a.tipoSanguineo()));
        return paraFicha(doadores.buscar(id));
    }

    /** RF02: registra a data da última doação. */
    @PutMapping("/{id}/ultima-doacao")
    public FichaResposta registrarUltimaDoacao(@PathVariable int id, @RequestBody UltimaDoacao u) {
        doadores.registrarUltimaDoacao(id, u.data());
        return paraFicha(doadores.buscar(id));
    }

    /** RF05: somente alertas compatíveis (tipo, cidade e intervalo). */
    @GetMapping("/{id}/alertas")
    public List<AlertaResposta> alertasCompativeis(@PathVariable int id) {
        return alertas.alertasCompativeis(doadores.buscar(id)).stream()
                .map(a -> new AlertaResposta(a.id(), a.instituicao().getNome(), a.local(),
                        a.tipoSolicitado().rotulo(), a.linkAgendamento(), a.dataPublicacao()))
                .toList();
    }

    private FichaResposta paraFicha(Doador d) {
        LocalDate ultima = d.getUltimaDoacao().orElse(null);
        LocalDate proxima = ultima == null ? null : RegrasDoacao.proximaDataPermitida(ultima);
        return new FichaResposta(d.getId(), d.getNome(), d.getDataNascimento(), d.getCidade(),
                d.getTipoSanguineo().rotulo(), ultima, d.podeDoarEm(LocalDate.now(clock)), proxima);
    }
}
