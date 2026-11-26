package cabenobolso.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;

/**
 * Tela de cadastro de participantes: código, nome e orçamento.
 * Só recebe as entradas e mostra a lista; as regras ficam no modelo.
 */
public class PainelParticipantes extends JPanel {

    private static final long serialVersionUID = 1L;

    private PlanejamentoController controller;

    private JTextField campoCodigo;
    private JTextField campoNome;
    private JTextField campoOrcamento;
    private JList<String> lista;
    private List<Participante> exibidos;

    public PainelParticipantes(PlanejamentoController controller) {
        this.controller = controller;
        this.exibidos = new ArrayList<Participante>();
        setLayout(new BorderLayout(10, 10));

        // Formulário
        JPanel formulario = new JPanel(new GridLayout(3, 2, 5, 5));
        campoCodigo = new JTextField();
        campoNome = new JTextField();
        campoOrcamento = new JTextField();
        formulario.add(new JLabel("Código:"));
        formulario.add(campoCodigo);
        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Orçamento disponível (R$):"));
        formulario.add(campoOrcamento);

        // Botões
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoEditar = new JButton("Editar selecionado");
        JButton botaoAlterar = new JButton("Salvar alteração");
        JButton botaoExcluir = new JButton("Excluir selecionado");
        JButton botaoLimpar = new JButton("Limpar campos");
        botoes.add(botaoAdicionar);
        botoes.add(botaoEditar);
        botoes.add(botaoAlterar);
        botoes.add(botaoExcluir);
        botoes.add(botaoLimpar);

        JPanel topo = new JPanel(new BorderLayout(5, 5));
        topo.add(new JLabel("Cadastro de participantes"), BorderLayout.NORTH);
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        lista = new JList<String>();
        add(new JScrollPane(lista), BorderLayout.CENTER);

        // Eventos: cada botão chama o controlador com o que foi digitado
        botaoAdicionar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (PainelParticipantes.this.controller.adicionarParticipante(
                        campoCodigo.getText(), campoNome.getText(), campoOrcamento.getText())) {
                    limparCampos();
                }
            }
        });

        botaoEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Participante selecionado = participanteSelecionado();
                if (selecionado != null) {
                    campoCodigo.setText("" + selecionado.getCodigo());
                    campoCodigo.setEditable(false); // o código não pode mudar
                    campoNome.setText(selecionado.getNome());
                    campoOrcamento.setText(Dinheiro.formatar(selecionado.getOrcamento()).replace("R$ ", ""));
                }
            }
        });

        botaoAlterar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (PainelParticipantes.this.controller.alterarParticipante(
                        campoCodigo.getText(), campoNome.getText(), campoOrcamento.getText())) {
                    limparCampos();
                }
            }
        });

        botaoExcluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Participante selecionado = participanteSelecionado();
                if (selecionado != null) {
                    PainelParticipantes.this.controller.excluirParticipante("" + selecionado.getCodigo());
                }
            }
        });

        botaoLimpar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limparCampos();
            }
        });
    }

    /** Redesenha a lista com os dados atuais do modelo. */
    public void atualizar() {
        exibidos = controller.getPlanejamento().getParticipantes();
        String[] linhas = new String[exibidos.size()];
        for (int i = 0; i < exibidos.size(); i++) {
            Participante p = exibidos.get(i);
            linhas[i] = "Código " + p.getCodigo() + "  |  " + p.getNome()
                    + "  |  Orçamento: " + Dinheiro.formatar(p.getOrcamento());
        }
        lista.setListData(linhas);
    }

    private Participante participanteSelecionado() {
        int indice = lista.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um participante na lista.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return exibidos.get(indice);
    }

    private void limparCampos() {
        campoCodigo.setText("");
        campoCodigo.setEditable(true);
        campoNome.setText("");
        campoOrcamento.setText("");
    }
}
