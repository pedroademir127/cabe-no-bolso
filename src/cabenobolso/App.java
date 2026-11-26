package cabenobolso;

import javax.swing.JFrame;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Planejamento;
import cabenobolso.persistencia.PersistenciaArquivo;
import cabenobolso.view.JanelaPrincipal;

/**
 * Ponto de entrada da aplicação: cria o modelo, a persistência,
 * o controlador e a janela, e liga uns aos outros (MVC).
 */
public class App {

    public static void main(String[] args) {
        Planejamento planejamento = new Planejamento("Meu planejamento");
        PlanejamentoController controller = new PlanejamentoController(planejamento, new PersistenciaArquivo());

        JanelaPrincipal janela = new JanelaPrincipal(controller);
        controller.setTela(janela);

        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(1250, 650);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
