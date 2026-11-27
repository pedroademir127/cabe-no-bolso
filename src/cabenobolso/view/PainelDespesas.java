package cabenobolso.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;

/**
 * Tela de despesas: incluir, editar e excluir, escolhendo o tipo
 * (fixa ou por pessoa) e marcando os participantes envolvidos.
 */
public class PainelDespesas extends JPanel {

    private static final long serialVersionUID = 1L;

    private PlanejamentoController controller;

    private JTextField campoDescricao;
    private JTextField campoValor;
    private JComboBox<String> comboTipo;
    private JComboBox<String> comboClassificacao;
    private JTextField campoPrioridade;
    private JPanel painelMarcacao;
    private List<JCheckBox> caixas;
    private List<Participante> participantesDasCaixas;
    private JLabel rotuloEdicao;
    private JList<String> lista;
    private List<Despesa> exibidas;
    private int idEmEdicao; // 0 = nenhuma despesa em edição

    public PainelDespesas(PlanejamentoController controller) {
        this.controller = controller;
        this.caixas = new ArrayList<JCheckBox>();
        this.participantesDasCaixas = new ArrayList<Participante>();
        this.exibidas = new ArrayList<Despesa>();
        this.idEmEdicao = 0;
        setLayout(new BorderLayout(10, 10));

        // Formulário
        JPanel formulario = new JPanel(new GridLayout(6, 2, 5, 5));
        campoDescricao = new JTextField();
        campoValor = new JTextField();
        comboTipo = new JComboBox<String>(new String[] { Planejamento.TIPO_FIXA, Planejamento.TIPO_POR_PESSOA });
        painelMarcacao = new JPanel(new GridLayout(0, 3));
        comboClassificacao = new JComboBox<String>(new String[] { "Essencial", "Opcional" });
        campoPrioridade = new JTextField();
        formulario.add(new JLabel("Descrição:"));
        formulario.add(campoDescricao);
        formulario.add(new JLabel("Valor informado (R$):"));
        formulario.add(campoValor);
        formulario.add(new JLabel("Tipo (Fixa = dividido; Por pessoa = cada um paga):"));
        formulario.add(comboTipo);
        formulario.add(new JLabel("Participantes envolvidos:"));
        formulario.add(painelMarcacao);
        formulario.add(new JLabel("Classificação para o simulador:"));
        formulario.add(comboClassificacao);
        formulario.add(new JLabel("Prioridade (só para opcional, inteiro maior que zero):"));
        formulario.add(campoPrioridade);

        // Botões
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoEditar = new JButton("Editar selecionada");
        JButton botaoSalvar = new JButton("Salvar alteração");
        JButton botaoExcluir = new JButton("Excluir selecionada");
        JButton botaoLimpar = new JButton("Limpar campos");
        rotuloEdicao = new JLabel(" ");
        botoes.add(botaoAdicionar);
        botoes.add(botaoEditar);
        botoes.add(botaoSalvar);
        botoes.add(botaoExcluir);
        botoes.add(botaoLimpar);
        botoes.add(rotuloEdicao);

        JPanel topo = new JPanel(new BorderLayout(5, 5));
        topo.add(new JLabel("Cadastro de despesas"), BorderLayout.NORTH);
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        lista = new JList<String>();
        add(new JScrollPane(lista), BorderLayout.CENTER);

        // Eventos
        botaoAdicionar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (PainelDespesas.this.controller.adicionarDespesa(campoDescricao.getText(), campoValor.getText(),
                        (String) comboTipo.getSelectedItem(), codigosMarcados(), opcionalSelecionado(),
                        campoPrioridade.getText())) {
                    limparCampos();
                }
            }
        });

        botaoEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Despesa selecionada = despesaSelecionada();
                if (selecionada != null) {
                    carregarNoFormulario(selecionada);
                }
            }
        });

        botaoSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (idEmEdicao == 0) {
                    JOptionPane.showMessageDialog(PainelDespesas.this,
                            "Primeiro selecione uma despesa e clique em \"Editar selecionada\".",
                            "Atenção", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (PainelDespesas.this.controller.editarDespesa(idEmEdicao, campoDescricao.getText(),
                        campoValor.getText(), (String) comboTipo.getSelectedItem(), codigosMarcados(),
                        opcionalSelecionado(), campoPrioridade.getText())) {
                    limparCampos();
                }
            }
        });

        botaoExcluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Despesa selecionada = despesaSelecionada();
                if (selecionada != null) {
                    int resposta = JOptionPane.showConfirmDialog(PainelDespesas.this,
                            "Excluir a despesa \"" + selecionada.getDescricao() + "\"?", "Confirmar",
                            JOptionPane.YES_NO_OPTION);
                    if (resposta == JOptionPane.YES_OPTION) {
                        PainelDespesas.this.controller.excluirDespesa(selecionada.getId());
                        limparCampos();
                    }
                }
            }
        });

        botaoLimpar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                limparCampos();
            }
        });
    }

    /** Redesenha as caixas de participantes e a lista de despesas. */
    public void atualizar() {
        Planejamento planejamento = controller.getPlanejamento();

        // Guarda o que estava marcado para não perder a seleção ao redesenhar
        Set<Integer> marcados = codigosMarcados();
        painelMarcacao.removeAll();
        caixas = new ArrayList<JCheckBox>();
        participantesDasCaixas = planejamento.getParticipantes();
        for (Participante p : participantesDasCaixas) {
            JCheckBox caixa = new JCheckBox(p.getCodigo() + " - " + p.getNome());
            caixa.setSelected(marcados.contains(p.getCodigo()));
            caixas.add(caixa);
            painelMarcacao.add(caixa);
        }
        painelMarcacao.validate();
        painelMarcacao.repaint();

        exibidas = planejamento.getDespesas();
        String[] linhas = new String[exibidas.size()];
        for (int i = 0; i < exibidas.size(); i++) {
            Despesa d = exibidas.get(i);
            String nomes = "";
            for (Participante p : d.getParticipantes()) {
                if (nomes.length() > 0) {
                    nomes = nomes + ", ";
                }
                nomes = nomes + p.getNome();
            }
            linhas[i] = d.getDescricao() + "  |  " + d.getTipo() + "  |  " + d.getClassificacao()
                    + "  |  Valor informado: "
                    + Dinheiro.formatar(d.getValorInformado()) + "  |  Custo total: "
                    + Dinheiro.formatar(d.getCustoTotal()) + "  |  Participantes: " + nomes;
        }
        lista.setListData(linhas);
    }

    /** Códigos dos participantes marcados. Set: não aceita repetição. */
    private Set<Integer> codigosMarcados() {
        Set<Integer> codigos = new TreeSet<Integer>();
        for (int i = 0; i < caixas.size(); i++) {
            if (caixas.get(i).isSelected()) {
                codigos.add(participantesDasCaixas.get(i).getCodigo());
            }
        }
        return codigos;
    }

    private boolean opcionalSelecionado() {
        return "Opcional".equals(comboClassificacao.getSelectedItem());
    }

    private void carregarNoFormulario(Despesa despesa) {
        idEmEdicao = despesa.getId();
        campoDescricao.setText(despesa.getDescricao());
        campoValor.setText(Dinheiro.formatar(despesa.getValorInformado()).replace("R$ ", ""));
        comboTipo.setSelectedItem(despesa.getTipo());
        for (int i = 0; i < caixas.size(); i++) {
            caixas.get(i).setSelected(despesa.envolve(participantesDasCaixas.get(i)));
        }
        if (despesa.isOpcional()) {
            comboClassificacao.setSelectedItem("Opcional");
            campoPrioridade.setText("" + despesa.getPrioridade());
        } else {
            comboClassificacao.setSelectedItem("Essencial");
            campoPrioridade.setText("");
        }
        rotuloEdicao.setText("Editando: " + despesa.getDescricao());
    }

    private Despesa despesaSelecionada() {
        int indice = lista.getSelectedIndex();
        if (indice < 0) {
            JOptionPane.showMessageDialog(this, "Selecione uma despesa na lista.",
                    "Atenção", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return exibidas.get(indice);
    }

    private void limparCampos() {
        idEmEdicao = 0;
        campoDescricao.setText("");
        campoValor.setText("");
        comboTipo.setSelectedIndex(0);
        comboClassificacao.setSelectedIndex(0);
        campoPrioridade.setText("");
        for (JCheckBox caixa : caixas) {
            caixa.setSelected(false);
        }
        rotuloEdicao.setText(" ");
    }
}
