package cabenobolso.view;

/**
 * O que o controlador precisa que a tela saiba fazer.
 * Usar uma interface deixa o controlador independente da janela Swing
 * (nos testes, por exemplo, usamos uma "tela falsa" que só guarda as mensagens).
 */
public interface TelaPlanejamento {

    /** Redesenha listas e resumo a partir do modelo. */
    public void atualizar();

    /** Mostra uma mensagem de erro de validação ou de arquivo. */
    public void mostrarErro(String mensagem);

    /** Mostra uma mensagem informativa (ex.: "Planejamento salvo"). */
    public void mostrarMensagem(String mensagem);
}
