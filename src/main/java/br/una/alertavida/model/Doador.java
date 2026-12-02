package br.una.alertavida.model;

import br.una.alertavida.exception.ValidacaoException;
import br.una.alertavida.util.Validacao;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Entidade Doador (RF01/RF02). Encapsulamento: campos privados, sem setters públicos genéricos;
 * toda alteração passa por métodos que revalidam, então o objeto nunca fica inconsistente.
 * LGPD: guarda somente o mínimo necessário (sem CPF, telefone ou endereço).
 */
public class Doador {
    private final int id;
    private final LocalDate dataNascimento;
    private String nome;
    private String cidade;
    private TipoSanguineo tipoSanguineo;
    private LocalDate ultimaDoacao; // null = nunca doou / não informado

    /** Valida todos os campos na criação: um Doador inválido não chega a existir. */
    public Doador(int id, String nome, LocalDate dataNascimento, String cidade,
                  TipoSanguineo tipoSanguineo, LocalDate hoje) {
        this.id = id;
        this.nome = Validacao.textoObrigatorio(nome, "Nome", 3, 100);
        this.dataNascimento = validarNascimento(dataNascimento, hoje);
        this.cidade = Validacao.textoObrigatorio(cidade, "Cidade", 2, 60);
        this.tipoSanguineo = Validacao.obrigatorio(tipoSanguineo, "Tipo sanguíneo");
    }

    /** Rejeita datas futuras e idades fora da faixa legal de doação. */
    private static LocalDate validarNascimento(LocalDate nascimento, LocalDate hoje) {
        Validacao.obrigatorio(nascimento, "Data de nascimento");
        if (nascimento.isAfter(hoje)) {
            throw new ValidacaoException("Data de nascimento não pode ser futura.");
        }
        int idade = RegrasDoacao.idade(nascimento, hoje);
        if (idade < RegrasDoacao.IDADE_MINIMA || idade > RegrasDoacao.IDADE_MAXIMA) {
            throw new ValidacaoException("Idade fora da faixa de doação ("
                    + RegrasDoacao.IDADE_MINIMA + " a " + RegrasDoacao.IDADE_MAXIMA + " anos).");
        }
        return nascimento;
    }

    /** RF02: atualiza a ficha. Valida tudo antes de alterar, para não gravar dados pela metade. */
    public void atualizarFicha(String novoNome, String novaCidade, TipoSanguineo novoTipo) {
        String nomeValido = Validacao.textoObrigatorio(novoNome, "Nome", 3, 100);
        String cidadeValida = Validacao.textoObrigatorio(novaCidade, "Cidade", 2, 60);
        TipoSanguineo tipoValido = Validacao.obrigatorio(novoTipo, "Tipo sanguíneo");
        this.nome = nomeValido;
        this.cidade = cidadeValida;
        this.tipoSanguineo = tipoValido;
    }

    /** RF02: registra a última doação; não aceita futuro nem data anterior à idade mínima. */
    public void registrarUltimaDoacao(LocalDate data, LocalDate hoje) {
        Validacao.obrigatorio(data, "Data da última doação");
        if (data.isAfter(hoje)) {
            throw new ValidacaoException("Data da última doação não pode ser futura.");
        }
        if (data.isBefore(dataNascimento.plusYears(RegrasDoacao.IDADE_MINIMA))) {
            throw new ValidacaoException("Data incompatível com a data de nascimento.");
        }
        this.ultimaDoacao = data;
    }

    /** Delega a regra a RegrasDoacao: o Doador só fornece o dado, não conhece o prazo. */
    public boolean podeDoarEm(LocalDate hoje) {
        return RegrasDoacao.intervaloCumprido(ultimaDoacao, hoje);
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public String getCidade() { return cidade; }
    public TipoSanguineo getTipoSanguineo() { return tipoSanguineo; }
    public Optional<LocalDate> getUltimaDoacao() { return Optional.ofNullable(ultimaDoacao); }

    /** LGPD: omite tipo sanguíneo e nascimento — logs e telas genéricas não vazam dado sensível. */
    @Override
    public String toString() {
        return "Doador#" + id + " " + nome + " (" + cidade + ")";
    }
}
