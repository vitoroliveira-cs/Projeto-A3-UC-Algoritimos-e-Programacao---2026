package br.una.alertavida.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Regras de doação em um único lugar (fonte única da verdade). Se o hemocentro mudar um
 * parâmetro, altera-se aqui e o sistema inteiro acompanha. Valores são referência
 * (Hemominas/Ministério da Saúde) e devem ser conferidos antes da apresentação final.
 */
public final class RegrasDoacao {
    public static final int IDADE_MINIMA = 16;
    public static final int IDADE_MAXIMA = 69;
    /** Conservador: 90 dias cobre mulheres (90) e homens (60) sem coletar sexo biológico (dado extra). */
    public static final int INTERVALO_MINIMO_DIAS = 90;

    private RegrasDoacao() { }

    /** Idade completa em anos na data informada. */
    public static int idade(LocalDate nascimento, LocalDate hoje) {
        return Period.between(nascimento, hoje).getYears();
    }

    /** Sem doação anterior, o intervalo está cumprido; caso contrário compara com a data limite. */
    public static boolean intervaloCumprido(LocalDate ultimaDoacao, LocalDate hoje) {
        return ultimaDoacao == null || !proximaDataPermitida(ultimaDoacao).isAfter(hoje);
    }

    /** Primeira data em que o doador volta a ser elegível. */
    public static LocalDate proximaDataPermitida(LocalDate ultimaDoacao) {
        return ultimaDoacao.plusDays(INTERVALO_MINIMO_DIAS);
    }

    /** RF06: requisitos básicos (texto de apoio; a triagem clínica é quem decide). */
    public static List<String> requisitosBasicos() {
        return List.of(
                "Ter entre " + IDADE_MINIMA + " e " + IDADE_MAXIMA + " anos (menores de 18 precisam de consentimento do responsável).",
                "Pesar no mínimo 50 kg.",
                "Estar em boa saúde e alimentado (evitar jejum).",
                "Apresentar documento oficial com foto.");
    }

    /** RF06: impedimentos temporários mais comuns. */
    public static List<String> impedimentosTemporarios() {
        return List.of(
                "Gripe, resfriado ou febre: aguardar a recuperação completa.",
                "Gestação, pós-parto e amamentação (prazos definidos na triagem).",
                "Tatuagem, piercing ou maquiagem definitiva recentes (em geral 6 a 12 meses).",
                "Bebida alcoólica nas últimas 12 horas.",
                "Vacinas, cirurgias e procedimentos odontológicos recentes (prazo varia).");
    }

    /** RF06: intervalos entre doações. */
    public static List<String> intervalos() {
        return List.of(
                "Padrão do sistema: mínimo de " + INTERVALO_MINIMO_DIAS + " dias entre doações de sangue.",
                "Referência: homens, 60 dias (até 4/ano); mulheres, 90 dias (até 3/ano).");
    }
}
