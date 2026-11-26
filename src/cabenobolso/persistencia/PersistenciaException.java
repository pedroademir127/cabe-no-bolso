package cabenobolso.persistencia;

/** Lançada quando não é possível salvar ou carregar o arquivo do planejamento. */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensagem) {
        super(mensagem);
    }
}
