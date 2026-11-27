package cabenobolso.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.model.ResultadoSimulacao;

/**
 * Tela do simulador de alternativas (objetivo extra).
 * Mostra as despesas mantidas e retiradas e compara, para cada participante,
 * o total original com o total simulado. O planejamento original não muda.
 */
public class PainelSimulador extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color COR_LINHAS = new Color(170, 170, 170);
    private static final Color COR_CABECALHO = new Color(225, 232, 240);
    private static final Color COR_EXCEDE = new Color(180, 0, 0);
    private static final Color COR_DENTRO = new Color(0, 120, 0);

    private PlanejamentoController controller;
    private JLabel rotuloSituacao;
    private JLabel rotuloMantidas;
    private JLabel rotuloRetiradas;
    private JLabel rotuloTotais;
    private JPanel tabela;

    public PainelSimulador(PlanejamentoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));

        JPanel topo = new JPanel(new GridLayout(5, 1, 3, 3));
        JPanel linhaBotao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoSimular = new JButton("Simular alternativas");
        linhaBotao.add(new JLabel("Mantém as essenciais e busca a maior soma de prioridades das opcionais que cabe no orçamento de todos."));
        linhaBotao.add(botaoSimular);
        rotuloSituacao = new JLabel("Clique em \"Simular alternativas\". O planejamento original não é alterado.");
        rotuloSituacao.setFont(new Font("SansSerif", Font.BOLD, 14));
        rotuloMantidas = new JLabel(" ");
        rotuloRetiradas = new JLabel(" ");
        rotuloTotais = new JLabel(" ");
        topo.add(linhaBotao);
        topo.add(rotuloSituacao);
        topo.add(rotuloMantidas);
        topo.add(rotuloRetiradas);
        topo.add(rotuloTotais);
        add(topo, BorderLayout.NORTH);

        tabela = new JPanel();
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(tabela, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);

        botaoSimular.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ResultadoSimulacao resultado = PainelSimulador.this.controller.simular();
                if (resultado != null) {
                    mostrar(resultado);
                }
            }
        });
    }

    /** Chamado quando o planejamento muda: a simulação anterior deixa de valer. */
    public void atualizar() {
        rotuloSituacao.setText("Clique em \"Simular alternativas\". O planejamento original não é alterado.");
        rotuloSituacao.setForeground(Color.BLACK);
        rotuloMantidas.setText(" ");
        rotuloRetiradas.setText(" ");
        rotuloTotais.setText(" ");
        tabela.removeAll();
        tabela.validate();
        tabela.repaint();
    }

    private void mostrar(ResultadoSimulacao resultado) {
        Planejamento planejamento = controller.getPlanejamento();
        List<Participante> participantes = planejamento.getParticipantes();

        if (resultado.temSolucao()) {
            rotuloSituacao.setText("Solução encontrada: soma de prioridades das opcionais mantidas = "
                    + resultado.getSomaPrioridades());
            rotuloSituacao.setForeground(COR_DENTRO);
        } else {
            rotuloSituacao.setText("Sem solução: só as despesas essenciais já passam do orçamento de alguém.");
            rotuloSituacao.setForeground(COR_EXCEDE);
        }
        rotuloMantidas.setText("Mantidas: " + listar(resultado.getMantidas()));
        rotuloRetiradas.setText("Retiradas: " + listar(resultado.getRetiradas()));
        rotuloTotais.setText("Custo total original: " + Dinheiro.formatar(planejamento.getCustoTotal())
                + "     Custo total simulado: " + Dinheiro.formatar(resultado.getCustoTotal()));

        tabela.removeAll();
        tabela.setLayout(new GridLayout(participantes.size() + 1, 6, 1, 1));
        tabela.setBackground(COR_LINHAS);
        celula("Código", true);
        celula("Participante", true);
        celula("Total original", true);
        if (resultado.temSolucao()) {
            celula("Total simulado", true);
        } else {
            celula("Só essenciais", true);
        }
        celula("Orçamento", true);
        celula("Situação na simulação", true);

        for (Participante p : participantes) {
            celula("" + p.getCodigo(), false);
            celula(p.getNome(), false);
            celula(Dinheiro.formatar(planejamento.totalDe(p)), false);
            celula(Dinheiro.formatar(resultado.totalDe(p)), false);
            celula(Dinheiro.formatar(p.getOrcamento()), false);
            JLabel situacao;
            if (resultado.temSolucao() || resultado.excessoDe(p) == 0) {
                situacao = celula("Dentro", false);
                situacao.setForeground(COR_DENTRO);
            } else {
                situacao = celula("Essenciais excedem " + Dinheiro.formatar(resultado.excessoDe(p)), false);
                situacao.setForeground(COR_EXCEDE);
            }
        }
        tabela.validate();
        tabela.repaint();
    }

    private String listar(List<Despesa> despesas) {
        if (despesas.isEmpty()) {
            return "nenhuma";
        }
        String texto = "";
        for (Despesa d : despesas) {
            if (texto.length() > 0) {
                texto = texto + ", ";
            }
            if (d.isOpcional()) {
                texto = texto + d.getDescricao() + " (opcional, prioridade " + d.getPrioridade() + ")";
            } else {
                texto = texto + d.getDescricao() + " (essencial)";
            }
        }
        return texto;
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
