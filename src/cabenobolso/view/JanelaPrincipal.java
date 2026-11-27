package cabenobolso.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import cabenobolso.controller.PlanejamentoController;

/**
 * Janela principal (a "V" do MVC).
 *
 * Usa CardLayout para alternar entre três painéis (participantes, despesas e resumo),
 * como se fossem abas. Os botões de cima trocam o painel visível ou acionam
 * as operações de arquivo, sempre através do controlador.
 */
public class JanelaPrincipal extends JFrame implements TelaPlanejamento {

    private static final long serialVersionUID = 1L;
    private static final String ARQUIVO_PADRAO = "planejamento.dat";

    private PlanejamentoController controller;

    private CardLayout cartoes;
    private JPanel areaCentral;
    private PainelParticipantes painelParticipantes;
    private PainelDespesas painelDespesas;
    private PainelResumo painelResumo;
    private PainelSimulador painelSimulador;
    private JLabel rotuloStatus;

    public JanelaPrincipal(PlanejamentoController controller) {
        super("Cabe no bolso - Planejador de despesas compartilhadas | Desenvolvido por Pedro Ademir");
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));

        // Barra de botões no topo
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoParticipantes = new JButton("Participantes");
        JButton botaoDespesas = new JButton("Despesas");
        JButton botaoResumo = new JButton("Resumo");
        JButton botaoSimulador = new JButton("Simulador");
        JButton botaoNovo = new JButton("Novo planejamento");
        JButton botaoSalvar = new JButton("Salvar");
        JButton botaoCarregar = new JButton("Carregar");
        barra.add(botaoParticipantes);
        barra.add(botaoDespesas);
        barra.add(botaoResumo);
        barra.add(botaoSimulador);
        barra.add(new JLabel("     |     "));
        barra.add(botaoNovo);
        barra.add(botaoSalvar);
        barra.add(botaoCarregar);
        add(barra, BorderLayout.NORTH);

        // Painéis no centro, um por vez (CardLayout)
        cartoes = new CardLayout();
        areaCentral = new JPanel(cartoes);
        painelParticipantes = new PainelParticipantes(controller);
        painelDespesas = new PainelDespesas(controller);
        painelResumo = new PainelResumo(controller);
        painelSimulador = new PainelSimulador(controller);
        areaCentral.add(painelParticipantes, "participantes");
        areaCentral.add(painelDespesas, "despesas");
        areaCentral.add(painelResumo, "resumo");
        areaCentral.add(painelSimulador, "simulador");
        add(areaCentral, BorderLayout.CENTER);

        rotuloStatus = new JLabel(" ");
        add(rotuloStatus, BorderLayout.SOUTH);

        // Eventos de navegação
        botaoParticipantes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cartoes.show(areaCentral, "participantes");
            }
        });
        botaoDespesas.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cartoes.show(areaCentral, "despesas");
            }
        });
        botaoResumo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cartoes.show(areaCentral, "resumo");
            }
        });
        botaoSimulador.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cartoes.show(areaCentral, "simulador");
            }
        });

        // Eventos de arquivo
        botaoNovo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nome = JOptionPane.showInputDialog(JanelaPrincipal.this,
                        "Nome do novo planejamento:", "Novo planejamento", JOptionPane.QUESTION_MESSAGE);
                if (nome != null) {
                    JanelaPrincipal.this.controller.novoPlanejamento(nome);
                    cartoes.show(areaCentral, "participantes");
                }
            }
        });
        botaoSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String caminho = (String) JOptionPane.showInputDialog(JanelaPrincipal.this,
                        "Nome do arquivo para salvar:", "Salvar", JOptionPane.QUESTION_MESSAGE, null, null,
                        ARQUIVO_PADRAO);
                if (caminho != null) {
                    JanelaPrincipal.this.controller.salvar(caminho);
                }
            }
        });
        botaoCarregar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String caminho = (String) JOptionPane.showInputDialog(JanelaPrincipal.this,
                        "Nome do arquivo para carregar:", "Carregar", JOptionPane.QUESTION_MESSAGE, null, null,
                        ARQUIVO_PADRAO);
                if (caminho != null) {
                    JanelaPrincipal.this.controller.carregar(caminho);
                }
            }
        });

        atualizar();
    }

    @Override
    public void atualizar() {
        painelParticipantes.atualizar();
        painelDespesas.atualizar();
        painelResumo.atualizar();
        painelSimulador.atualizar();
        rotuloStatus.setText("Planejamento: " + controller.getPlanejamento().getNome());
    }

    @Override
    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Não foi possível concluir", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void mostrarMensagem(String mensagem) {
        rotuloStatus.setText(mensagem);
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }
}
