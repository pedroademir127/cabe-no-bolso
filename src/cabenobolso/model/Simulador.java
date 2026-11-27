package cabenobolso.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Simulador de alternativas (objetivo extra, seção 7 da proposta).
 *
 * Mantém todas as despesas essenciais e procura, entre as opcionais, a combinação
 * com a MAIOR SOMA DE PRIORIDADES em que nenhum participante passa do orçamento.
 *
 * Algoritmo (busca exaustiva):
 *  1. Calcula o total de cada participante só com as essenciais.
 *     Se alguém já passa do orçamento, não existe solução: devolve os excessos.
 *  2. Com n opcionais (no máximo 10), existem 2^n combinações (no máximo 1024).
 *     Cada combinação é representada por um número de 0 a 2^n - 1: o bit i ligado
 *     quer dizer que a opcional i fica no planejamento.
 *  3. Para cada combinação, soma as essenciais com as opcionais escolhidas e
 *     verifica o orçamento de todos. Entre as que cabem, guarda a de maior soma de
 *     prioridades (em caso de empate, fica a primeira encontrada, o que a proposta aceita).
 *
 * Como testa todas as combinações, a resposta encontrada é sempre a de prioridade máxima.
 * O planejamento original não é alterado: só são lidos os seus dados.
 */
public class Simulador {

    public static final int MAXIMO_OPCIONAIS = 10;

    public ResultadoSimulacao simular(Planejamento planejamento) throws RegraNegocioException {
        List<Participante> participantes = planejamento.getParticipantes();
        List<Despesa> essenciais = new ArrayList<Despesa>();
        List<Despesa> opcionais = new ArrayList<Despesa>();
        for (Despesa despesa : planejamento.getDespesas()) {
            if (despesa.isOpcional()) {
                opcionais.add(despesa);
            } else {
                essenciais.add(despesa);
            }
        }

        if (participantes.isEmpty()) {
            throw new RegraNegocioException("Cadastre participantes antes de simular.");
        }
        if (opcionais.size() > MAXIMO_OPCIONAIS) {
            throw new RegraNegocioException("O simulador aceita no máximo " + MAXIMO_OPCIONAIS
                    + " despesas opcionais. Este planejamento tem " + opcionais.size() + ".");
        }

        // 1. Totais só com as essenciais
        long[] baseEssenciais = new long[participantes.size()];
        boolean essenciaisCabem = true;
        for (int p = 0; p < participantes.size(); p++) {
            for (Despesa despesa : essenciais) {
                baseEssenciais[p] = baseEssenciais[p] + despesa.valorDe(participantes.get(p));
            }
            if (baseEssenciais[p] > participantes.get(p).getOrcamento()) {
                essenciaisCabem = false;
            }
        }

        if (!essenciaisCabem) {
            ResultadoSimulacao semSolucao = new ResultadoSimulacao(false);
            long custo = 0;
            for (Despesa despesa : essenciais) {
                semSolucao.adicionarMantida(despesa);
                custo = custo + despesa.getCustoTotal();
            }
            for (Despesa despesa : opcionais) {
                semSolucao.adicionarRetirada(despesa);
            }
            for (int p = 0; p < participantes.size(); p++) {
                Participante participante = participantes.get(p);
                semSolucao.definirTotal(participante.getCodigo(), baseEssenciais[p]);
                long excesso = baseEssenciais[p] - participante.getOrcamento();
                if (excesso > 0) {
                    semSolucao.definirExcesso(participante.getCodigo(), excesso);
                }
            }
            semSolucao.definirCustoTotal(custo);
            return semSolucao;
        }

        // 2 e 3. Testa todas as combinações de opcionais
        int quantidadeCombinacoes = 1 << opcionais.size(); // 2 elevado a n
        int melhorCombinacao = 0; // sem opcionais sempre cabe, pois as essenciais cabem
        int melhorSoma = 0;

        for (int combinacao = 0; combinacao < quantidadeCombinacoes; combinacao++) {
            int somaPrioridades = 0;
            for (int i = 0; i < opcionais.size(); i++) {
                if (estaNaCombinacao(combinacao, i)) {
                    somaPrioridades = somaPrioridades + opcionais.get(i).getPrioridade();
                }
            }
            if (somaPrioridades <= melhorSoma) {
                continue; // não melhora a resposta atual
            }
            boolean cabe = true;
            for (int p = 0; p < participantes.size() && cabe; p++) {
                long total = baseEssenciais[p];
                for (int i = 0; i < opcionais.size(); i++) {
                    if (estaNaCombinacao(combinacao, i)) {
                        total = total + opcionais.get(i).valorDe(participantes.get(p));
                    }
                }
                if (total > participantes.get(p).getOrcamento()) {
                    cabe = false;
                }
            }
            if (cabe) {
                melhorSoma = somaPrioridades;
                melhorCombinacao = combinacao;
            }
        }

        // Monta o resultado da melhor combinação
        ResultadoSimulacao resultado = new ResultadoSimulacao(true);
        long custo = 0;
        for (Despesa despesa : planejamento.getDespesas()) {
            int indiceOpcional = opcionais.indexOf(despesa);
            boolean mantida = !despesa.isOpcional() || estaNaCombinacao(melhorCombinacao, indiceOpcional);
            if (mantida) {
                resultado.adicionarMantida(despesa);
                custo = custo + despesa.getCustoTotal();
            } else {
                resultado.adicionarRetirada(despesa);
            }
        }
        for (Participante participante : participantes) {
            long total = 0;
            for (Despesa despesa : resultado.getMantidas()) {
                total = total + despesa.valorDe(participante);
            }
            resultado.definirTotal(participante.getCodigo(), total);
        }
        resultado.definirSomaPrioridades(melhorSoma);
        resultado.definirCustoTotal(custo);
        return resultado;
    }

    /** Verifica se o bit "posicao" está ligado no número da combinação. */
    private boolean estaNaCombinacao(int combinacao, int posicao) {
        return ((combinacao >> posicao) & 1) == 1;
    }
}
