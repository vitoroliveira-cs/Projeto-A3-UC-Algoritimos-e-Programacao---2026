package br.una.alertavida;

import br.una.alertavida.model.RegrasDoacao;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** RF06: requisitos básicos, impedimentos temporários e intervalos. Dados públicos, sem login. */
@RestController
@RequestMapping("/api/regras")
public class RegrasController {
    public record Regras(List<String> requisitosBasicos, List<String> impedimentosTemporarios,
                         List<String> intervalos) {}

    @GetMapping
    public Regras regras() {
        return new Regras(RegrasDoacao.requisitosBasicos(), RegrasDoacao.impedimentosTemporarios(),
                RegrasDoacao.intervalos());
    }
}
