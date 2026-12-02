package br.una.alertavida;

import br.una.alertavida.model.Administrador;
import br.una.alertavida.model.Doador;
import br.una.alertavida.model.Instituicao;
import br.una.alertavida.model.TipoInstituicao;
import br.una.alertavida.model.TipoSanguineo;
import br.una.alertavida.service.AlertaService;
import br.una.alertavida.service.DoadorService;
import br.una.alertavida.service.InstituicaoService;

import java.time.Clock;
import java.time.LocalDate;

/** Dados fictícios para a demonstração (java ... Main --demo). CNPJs são válidos apenas matematicamente. */
final class DadosDemo {
    private DadosDemo() { }

    /** Reutiliza os serviços reais: a demo exercita as mesmas regras do uso normal. */
    static void carregar(DoadorService doadores, InstituicaoService instituicoes, AlertaService alertas,
                         Administrador admin, Clock clock) {
        LocalDate hoje = LocalDate.now(clock);
        Instituicao hemocentro = instituicoes.cadastrar("Hemocentro Regional (demo)", "11.222.333/0001-81",
                TipoInstituicao.HEMOCENTRO, "Sete Lagoas", "https://exemplo.org/hemocentro");
        instituicoes.cadastrar("Hospital Exemplo (demo, pendente)", "11.444.777/0001-61",
                TipoInstituicao.HOSPITAL, "Sete Lagoas", "contato@hospital-exemplo.org");
        admin.aprovar(hemocentro);
        alertas.publicar(hemocentro.getId(), "Rua das Flores, 100", TipoSanguineo.O_POSITIVO,
                "https://exemplo.org/agendar-o");
        alertas.publicar(hemocentro.getId(), "Rua das Flores, 100", TipoSanguineo.A_NEGATIVO,
                "https://exemplo.org/agendar-a");
        doadores.cadastrar("João Demo", hoje.minusYears(25), "Sete Lagoas", TipoSanguineo.O_POSITIVO);
        Doador maria = doadores.cadastrar("Maria Demo", hoje.minusYears(30), "Sete Lagoas", TipoSanguineo.O_POSITIVO);
        doadores.registrarUltimaDoacao(maria.getId(), hoje.minusDays(30));
    }
}
