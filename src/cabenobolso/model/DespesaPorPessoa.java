package cabenobolso.model;

import java.util.List;

/**
 * Despesa cobrada POR PESSOA: cada participante selecionado paga o valor informado.
 * Ex.: almoço de R$ 20,00 para 3 pessoas = R$ 20,00 cada e R$ 60,00 no total.
 */
public class DespesaPorPessoa extends Despesa {

    private static final long serialVersionUID = 1L;

    public DespesaPorPessoa(int id, String descricao, long valorUnitario, List<Participante> participantes) {
        super(id, descricao, valorUnitario, participantes);
    }

    public DespesaPorPessoa(int id, String descricao, long valorUnitario, List<Participante> participantes,
            boolean opcional, int prioridade) {
        super(id, descricao, valorUnitario, participantes, opcional, prioridade);
    }

    @Override
    public long valorDe(Participante participante) {
        if (envolve(participante)) {
            return getValorInformado();
        }
        return 0; // quem não participa tem contribuição zero
    }

    @Override
    public long getCustoTotal() {
        return getValorInformado() * quantidadeParticipantes();
    }

    @Override
    public String getTipo() {
        return "Por pessoa";
    }
}
