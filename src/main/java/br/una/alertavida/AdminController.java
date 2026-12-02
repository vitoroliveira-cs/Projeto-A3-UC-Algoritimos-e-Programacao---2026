package br.una.alertavida;

import br.una.alertavida.model.Administrador;
import br.una.alertavida.service.InstituicaoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** API do Administrador: moderação de cadastros (RF03). Sem autenticação por estar fora do escopo. */
@RestController
@RequestMapping("/api/admin/instituicoes")
public class AdminController {
    private final InstituicaoService instituicoes;
    private final Administrador administrador;

    public AdminController(InstituicaoService instituicoes, Administrador administrador) {
        this.instituicoes = instituicoes;
        this.administrador = administrador;
    }

    /** Pendentes por padrão; ?todas=true lista também aprovadas e rejeitadas. */
    @GetMapping
    public List<InstituicaoController.InstituicaoResposta> listar(@RequestParam(defaultValue = "false") boolean todas) {
        var lista = todas ? instituicoes.listarTodas() : instituicoes.listarPendentes();
        return lista.stream().map(InstituicaoController::resposta).toList();
    }

    @PostMapping("/{id}/aprovar")
    public InstituicaoController.InstituicaoResposta aprovar(@PathVariable int id) {
        instituicoes.aprovar(administrador, id);
        return InstituicaoController.resposta(instituicoes.buscar(id));
    }

    @PostMapping("/{id}/rejeitar")
    public InstituicaoController.InstituicaoResposta rejeitar(@PathVariable int id) {
        instituicoes.rejeitar(administrador, id);
        return InstituicaoController.resposta(instituicoes.buscar(id));
    }
}
