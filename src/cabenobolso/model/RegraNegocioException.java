package cabenobolso.model;

/**
 * Lançada quando uma operação viola uma regra do planejamento
 * (campo vazio, código duplicado, valor inválido, vínculo proibido...).
 * O modelo valida tudo ANTES de alterar o estado, então quando esta
 * exceção é lançada os dados continuam como estavam.
 */
public class RegraNegocioException extends Exception {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
