package cabenobolso.model;

import java.util.List;

/**
 * Despesa com valor FIXO, dividido entre os participantes selecionados.
 *
 * Regra dos centavos: a divisão é feita em centavos e o que sobra é
 * distribuído de 1 em 1 centavo, em ordem crescente de código.
 * Ex.: R$ 100,00 para os códigos 1, 2 e 3:
 *   10000 / 3 = 3333 e sobra 1 -> código 1 paga 3334, os outros 3333.
 *   Resultado: R$ 33,34 + R$ 33,33 + R$ 33,33 = R$ 100,00.
 */
public class DespesaFixa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaFixa(int id, String descricao, long valor, List<Participante> participantes) {
        super(id, descricao, valor, participantes);
    }

    public DespesaFixa(int id, String descricao, long valor, List<Participante> participantes,
            boolean opcional, int prioridade) {
        super(id, descricao, valor, participantes, opcional, prioridade);
    }

    @Override
    public long valorDe(Participante participante) {
        int posicao = posicaoDe(participante);
        if (posicao < 0) {
            return 0; // quem não participa tem contribuição zero
        }
        long parteBase = getValorInformado() / quantidadeParticipantes();
        long sobra = getValorInformado() % quantidadeParticipantes();
        if (posicao < sobra) {
            return parteBase + 1;
        }
        return parteBase;
    }

    @Override
    public long getCustoTotal() {
        return getValorInformado();
    }

    @Override
    public String getTipo() {
        return "Fixa";
    }
}
