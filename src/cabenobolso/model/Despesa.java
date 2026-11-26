package cabenobolso.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe ABSTRATA que representa qualquer despesa do planejamento.
 *
 * Ela guarda o que toda despesa tem em comum (descrição, valor informado e
 * participantes envolvidos), mas não sabe dividir o valor: cada subclasse
 * implementa o seu próprio cálculo (polimorfismo).
 *   - DespesaFixa: divide o valor informado entre os participantes;
 *   - DespesaPorPessoa: cobra o valor informado de cada participante.
 *
 * O restante do sistema usa sempre referências do tipo Despesa, por exemplo:
 *   Despesa d = new DespesaFixa(...);
 *   d.valorDe(participante);   // executa o cálculo da DespesaFixa
 */
public abstract class Despesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String descricao;
    private long valorInformado; // em centavos
    /** Participantes envolvidos, sem repetição, em ordem crescente de código. */
    private List<Participante> participantes;

    public Despesa(int id, String descricao, long valorInformado, List<Participante> participantes) {
        this.id = id;
        this.descricao = descricao;
        this.valorInformado = valorInformado;
        this.participantes = new ArrayList<Participante>(participantes);
    }

    /** Quanto o participante paga nesta despesa, em centavos (zero se não participa). */
    public abstract long valorDe(Participante participante);

    /** Custo total da despesa para o grupo, em centavos. */
    public abstract long getCustoTotal();

    /** Nome do tipo da despesa ("Fixa" ou "Por pessoa"). */
    public abstract String getTipo();

    public boolean envolve(Participante participante) {
        return participantes.contains(participante);
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public long getValorInformado() {
        return valorInformado;
    }

    /** Devolve uma cópia da lista, para ninguém alterar os participantes por fora. */
    public List<Participante> getParticipantes() {
        return new ArrayList<Participante>(participantes);
    }

    /** Posição do participante na lista (ou -1 se não participa). Usado pelas subclasses. */
    protected int posicaoDe(Participante participante) {
        return participantes.indexOf(participante);
    }

    protected int quantidadeParticipantes() {
        return participantes.size();
    }
}
