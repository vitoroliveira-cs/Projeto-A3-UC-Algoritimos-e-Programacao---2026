package br.una.alertavida;

import br.una.alertavida.exception.ValidacaoException;
import br.una.alertavida.model.Instituicao;
import br.una.alertavida.model.TipoInstituicao;
import br.una.alertavida.model.TipoSanguineo;
import br.una.alertavida.service.AlertaService;
import br.una.alertavida.service.InstituicaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** API do perfil Instituição (RF03, RF04). */
@RestController
@RequestMapping("/api/instituicoes")
public class InstituicaoController {

    public record NovaInstituicao(String nome, String cnpj, String tipo, String cidade, String canalOficial) {}
    public record InstituicaoResposta(int id, String nome, String cnpj, String tipo, String cidade,
                                      String canalOficial, String status) {}
    public record NovoAlerta(String local, String tipoSanguineo, String link) {}
    public record MeuAlerta(int id, String local, String tipo, String link, LocalDate publicadoEm) {}

    private final InstituicaoService instituicoes;
    private final AlertaService alertas;

    public InstituicaoController(InstituicaoService instituicoes, AlertaService alertas) {
        this.instituicoes = instituicoes;
        this.alertas = alertas;
    }

    /** RF03: cadastro; nasce PENDENTE até o Administrador decidir. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstituicaoResposta cadastrar(@RequestBody NovaInstituicao n) {
        return resposta(instituicoes.cadastrar(n.nome(), n.cnpj(), tipo(n.tipo()), n.cidade(), n.canalOficial()));
    }

    /** "Login" pelo CNPJ (autenticação real está fora do escopo). */
    @GetMapping("/buscar")
    public InstituicaoResposta buscarPorCnpj(@RequestParam String cnpj) {
        return resposta(instituicoes.buscarPorCnpj(cnpj));
    }

    /** Atualiza o status exibido (a instituição pode ter sido aprovada nesse meio tempo). */
    @GetMapping("/{id}")
    public InstituicaoResposta buscar(@PathVariable int id) {
        return resposta(instituicoes.buscar(id));
    }

    /** RF04: a regra "só aprovada publica" é imposta pelo domínio (construtor de Alerta). */
    @PostMapping("/{id}/alertas")
    @ResponseStatus(HttpStatus.CREATED)
    public MeuAlerta publicar(@PathVariable int id, @RequestBody NovoAlerta n) {
        return paraMeuAlerta(alertas.publicar(id, n.local(), TipoSanguineo.deRotulo(n.tipoSanguineo()), n.link()));
    }

    @GetMapping("/{id}/alertas")
    public List<MeuAlerta> meusAlertas(@PathVariable int id) {
        instituicoes.buscar(id); // falha com mensagem clara se o ID não existir
        return alertas.alertasDaInstituicao(id).stream().map(InstituicaoController::paraMeuAlerta).toList();
    }

    public static InstituicaoResposta resposta(Instituicao i) {
        return new InstituicaoResposta(i.getId(), i.getNome(), i.getCnpj().formatado(), i.getTipo().toString(),
                i.getCidade(), i.getCanalOficial(), i.getStatus().name());
    }

    private static MeuAlerta paraMeuAlerta(br.una.alertavida.model.Alerta a) {
        return new MeuAlerta(a.id(), a.local(), a.tipoSolicitado().rotulo(), a.linkAgendamento(), a.dataPublicacao());
    }

    /** Converte o texto do formulário no enum; entrada desconhecida vira erro de validação (HTTP 400). */
    private static TipoInstituicao tipo(String texto) {
        try {
            return TipoInstituicao.valueOf(texto == null ? "" : texto.strip().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException("Tipo de instituição inválido.");
        }
    }
}
