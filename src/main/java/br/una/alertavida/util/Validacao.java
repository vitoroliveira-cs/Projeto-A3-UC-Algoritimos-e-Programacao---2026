package br.una.alertavida.util;

import br.una.alertavida.exception.ValidacaoException;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Validações reutilizáveis. Centralizar evita regras duplicadas (DRY) e garante a mesma
 * mensagem de erro em todo o sistema.
 */
public final class Validacao {
    private Validacao() { }

    /** Garante que um objeto obrigatório não é nulo; falha cedo com mensagem amigável. */
    public static <T> T obrigatorio(T valor, String campo) {
        if (valor == null) {
            throw new ValidacaoException(campo + " é obrigatório.");
        }
        return valor;
    }

    /** Remove espaços extras e valida o tamanho. Retorna o texto já higienizado. */
    public static String textoObrigatorio(String valor, String campo, int min, int max) {
        String limpo = valor == null ? "" : valor.strip().replaceAll("\\s+", " ");
        if (limpo.length() < min || limpo.length() > max) {
            throw new ValidacaoException(campo + " deve ter entre " + min + " e " + max + " caracteres.");
        }
        return limpo;
    }

    /** Remove acentos e caixa: "São Paulo" e "sao paulo" viram o mesmo texto. */
    public static String normalizar(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .strip();
    }

    /** Compara cidades ignorando acento/caixa, evitando que "Sete Lagoas" ≠ "sete lagoas" quebre o RF05. */
    public static boolean mesmaCidade(String a, String b) {
        return normalizar(a).equals(normalizar(b));
    }

    /** Aceita apenas URL https com host: reduz risco de links maliciosos em alertas. */
    public static String urlHttps(String valor, String campo) {
        try {
            URI uri = new URI(valor == null ? "" : valor.strip());
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
                throw new ValidacaoException(campo + " deve ser uma URL https válida.");
            }
            return uri.toString();
        } catch (URISyntaxException e) {
            throw new ValidacaoException(campo + " deve ser uma URL https válida.");
        }
    }
}
