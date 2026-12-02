package br.una.alertavida.repository;

import br.una.alertavida.model.Doador;

/** Armazena doadores. Só herda o CRUD básico: não há consulta específica nesta sprint. */
public class DoadorRepository extends RepositorioMemoria<Doador> {
    public DoadorRepository() {
        super(Doador::getId);
    }
}
