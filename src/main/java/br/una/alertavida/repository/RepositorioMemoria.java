package br.una.alertavida.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * Repositório genérico em memória (Map + ordem de inserção). Isola o "onde os dados ficam":
 * trocar por banco de dados no futuro afeta só esta camada, não as regras de negócio.
 * Map dá busca por ID em O(1), melhor que varrer uma lista a cada consulta.
 */
public class RepositorioMemoria<T> {
    private final Map<Integer, T> itens = new LinkedHashMap<>();
    private final ToIntFunction<T> extratorId;
    private int ultimoId = 0;

    protected RepositorioMemoria(ToIntFunction<T> extratorId) {
        this.extratorId = extratorId;
    }

    /** IDs sequenciais gerados aqui, para que o ID nunca dependa do que o usuário digita. */
    public int proximoId() {
        return ++ultimoId;
    }

    public void salvar(T item) {
        itens.put(extratorId.applyAsInt(item), item);
    }

    public Optional<T> buscarPorId(int id) {
        return Optional.ofNullable(itens.get(id));
    }

    /** Devolve cópia: quem consulta não consegue alterar a coleção interna (encapsulamento). */
    public List<T> listar() {
        return new ArrayList<>(itens.values());
    }
}
