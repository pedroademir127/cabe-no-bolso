package cabenobolso.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Resultado de uma simulação (objetivo extra).
 * Guarda as despesas mantidas e retiradas e os novos totais por participante.
 * Quando não existe solução, guarda quanto cada participante passa do orçamento
 * só com as despesas essenciais.
 *
 * É um objeto separado do Planejamento: a simulação nunca altera o planejamento original.
 */
public class ResultadoSimulacao {

    private boolean temSolucao;
    private List<Despesa> mantidas;
    private List<Despesa> retiradas;
    /** Código do participante -> total simulado (ou total só com essenciais, se não houver solução). */
    private Map<Integer, Long> totais;
    /** Código do participante -> excesso só com as essenciais (preenchido quando não há solução). */
    private Map<Integer, Long> excessos;
    private int somaPrioridades;
    private long custoTotal;

    ResultadoSimulacao(boolean temSolucao) {
        this.temSolucao = temSolucao;
        this.mantidas = new ArrayList<Despesa>();
        this.retiradas = new ArrayList<Despesa>();
        this.totais = new TreeMap<Integer, Long>();
        this.excessos = new TreeMap<Integer, Long>();
    }

    public boolean temSolucao() {
        return temSolucao;
    }

    public List<Despesa> getMantidas() {
        return new ArrayList<Despesa>(mantidas);
    }

    public List<Despesa> getRetiradas() {
        return new ArrayList<Despesa>(retiradas);
    }

    /** Total simulado do participante, em centavos. */
    public long totalDe(Participante participante) {
        Long valor = totais.get(participante.getCodigo());
        if (valor == null) {
            return 0;
        }
        return valor;
    }

    /** Quanto o participante passa do orçamento só com as essenciais (zero se couber). */
    public long excessoDe(Participante participante) {
        Long valor = excessos.get(participante.getCodigo());
        if (valor == null) {
            return 0;
        }
        return valor;
    }

    public int getSomaPrioridades() {
        return somaPrioridades;
    }

    public long getCustoTotal() {
        return custoTotal;
    }

    // Usados apenas pelo Simulador (visibilidade de pacote)

    void adicionarMantida(Despesa despesa) {
        mantidas.add(despesa);
    }

    void adicionarRetirada(Despesa despesa) {
        retiradas.add(despesa);
    }

    void definirTotal(int codigo, long total) {
        totais.put(codigo, total);
    }

    void definirExcesso(int codigo, long excesso) {
        excessos.put(codigo, excesso);
    }

    void definirSomaPrioridades(int soma) {
        this.somaPrioridades = soma;
    }

    void definirCustoTotal(long custo) {
        this.custoTotal = custo;
    }
}
