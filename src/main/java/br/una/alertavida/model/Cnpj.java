package br.una.alertavida.model;

import br.una.alertavida.exception.ValidacaoException;

/**
 * Value Object imutável (record): um Cnpj só existe se for válido. Assim, qualquer código que
 * receba um Cnpj não precisa revalidar ("tornar estados inválidos irrepresentáveis").
 */
public record Cnpj(String numero) {

    /** Construtor compacto: normaliza para só dígitos e valida tamanho e dígitos verificadores. */
    public Cnpj {
        String digitos = numero == null ? "" : numero.replaceAll("\\D", "");
        if (digitos.length() != 14 || todosIguais(digitos) || !digitosVerificadoresOk(digitos)) {
            throw new ValidacaoException("CNPJ inválido.");
        }
        numero = digitos;
    }

    /** "11111111111111" passa no cálculo dos dígitos, mas não é um CNPJ real. */
    private static boolean todosIguais(String d) {
        return d.chars().distinct().count() == 1;
    }

    /** Confere os dois dígitos verificadores (posições 13 e 14). */
    private static boolean digitosVerificadoresOk(String d) {
        return calcularDigito(d, 12) == d.charAt(12) - '0'
                && calcularDigito(d, 13) == d.charAt(13) - '0';
    }

    /** Módulo 11 com pesos cíclicos (2..9) da direita para a esquerda, conforme a Receita Federal. */
    private static int calcularDigito(String d, int tamanho) {
        int peso = tamanho - 7;
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * peso--;
            if (peso < 2) {
                peso = 9;
            }
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    /** Formato de exibição 00.000.000/0000-00 (o armazenamento continua só com dígitos). */
    public String formatado() {
        return numero.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
    }

    @Override
    public String toString() {
        return formatado();
    }
}
