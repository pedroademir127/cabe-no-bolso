package cabenobolso.persistencia;

import cabenobolso.model.Planejamento;

/**
 * Contrato (interface) de persistência: qualquer forma de guardar o planejamento
 * precisa saber salvar e carregar. O controlador conhece só esta interface,
 * então seria possível trocar o arquivo por outro meio sem mudar o resto do sistema.
 */
public interface Persistencia {

    public void salvar(Planejamento planejamento, String caminho) throws PersistenciaException;

    public Planejamento carregar(String caminho) throws PersistenciaException;
}
