package cabenobolso.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;

/**
 * Resumo do planejamento em forma de tabela (montada com GridLayout e JLabels):
 * uma linha por participante, uma coluna por despesa, o total individual,
 * o orçamento e a situação. Embaixo, o custo total do planejamento.
 */
public class PainelResumo extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COR_LINHAS = new Color(170, 170, 170);
    private static final Color COR_CABECALHO = new Color(225, 232, 240);
    private static final Color COR_EXCEDE = new Color(180, 0, 0);
    private static final Color COR_DENTRO = new Color(0, 120, 0);

    private PlanejamentoController controller;
    private JPanel tabela;
    private JLabel rotuloTitulo;
    private JLabel rotuloCustoTotal;

    public PainelResumo(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));

        rotuloTitulo = new JLabel();
        rotuloTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        add(rotuloTitulo, BorderLayout.NORTH);

        tabela = new JPanel();
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(tabela, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);

        rotuloCustoTotal = new JLabel();
        rotuloCustoTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(rotuloCustoTotal, BorderLayout.SOUTH);
    }

    public void atualizar() {
        Planejamento planejamento = controller.getPlanejamento();
        List<Participante> participantes = planejamento.getParticipantes();
        List<Despesa> despesas = planejamento.getDespesas();

        rotuloTitulo.setText("Resumo: " + planejamento.getNome());

        int colunas = 2 + despesas.size() + 3; // código, nome, despesas..., total, orçamento, situação
        int linhas = 1 + participantes.size() + 1; // cabeçalho, participantes, linha de custo por despesa

        tabela.removeAll();
        tabela.setLayout(new GridLayout(linhas, colunas, 1, 1));
        tabela.setBackground(COR_LINHAS); // o espaço de 1px entre células vira a "linha" da tabela

        // Cabeçalho
        celula("Código", true);
        celula("Participante", true);
        for (Despesa d : despesas) {
            celula(d.getDescricao(), true);
        }
        celula("Total", true);
        celula("Orçamento", true);
        celula("Situação", true);

        // Uma linha por participante
        for (Participante p : participantes) {
            celula("" + p.getCodigo(), false);
            celula(p.getNome(), false);
            for (Despesa d : despesas) {
                celula(Dinheiro.formatar(d.valorDe(p)).replace("R$ ", ""), false);
            }
            celula(Dinheiro.formatar(planejamento.totalDe(p)), false);
            celula(Dinheiro.formatar(p.getOrcamento()), false);

            JLabel situacao;
            if (planejamento.estaDentroDoOrcamento(p)) {
                situacao = celula("Dentro", false);
                situacao.setForeground(COR_DENTRO);
            } else {
                situacao = celula("Excede " + Dinheiro.formatar(planejamento.excessoDe(p)), false);
                situacao.setForeground(COR_EXCEDE);
            }
        }

        // Linha final: custo de cada despesa
        celula("", true);
        celula("Custo da despesa", true);
        for (Despesa d : despesas) {
            celula(Dinheiro.formatar(d.getCustoTotal()).replace("R$ ", ""), true);
        }
        celula(Dinheiro.formatar(planejamento.getCustoTotal()), true);
        celula("", true);
        celula("", true);

        rotuloCustoTotal.setText("Custo total do planejamento: " + Dinheiro.formatar(planejamento.getCustoTotal()));

        tabela.validate();
        tabela.repaint();
    }

    private JLabel celula(String texto, boolean destaque) {
        JLabel rotulo = new JLabel(texto, SwingConstants.CENTER);
        rotulo.setOpaque(true);
        if (destaque) {
            rotulo.setBackground(COR_CABECALHO);
            rotulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        } else {
            rotulo.setBackground(Color.WHITE);
            rotulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        }
        tabela.add(rotulo);
        return rotulo;
    }
}
