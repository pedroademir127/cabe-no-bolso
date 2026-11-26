package cabenobolso.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Representa a atividade planejada (o passeio), com seus participantes e despesas.
 *
 * É a classe central do modelo: todo cadastro, alteração e exclusão passa por aqui.
 * Cada método VALIDA os dados primeiro e só depois altera o estado. Se algo estiver
 * errado, lança RegraNegocioException e nada é modificado.
 *
 * Coleções usadas:
 *  - Map<Integer, Participante> com TreeMap: a chave é o código, que é único
 *    (o Map não aceita chave repetida) e o TreeMap mantém os códigos em ordem
 *    crescente, que é a ordem usada na divisão dos centavos.
 *  - List<Despesa> com ArrayList: as despesas ficam na ordem em que foram
 *    cadastradas e são acessadas pela posição.
 *  - Set<Integer> (recebido nos métodos de despesa): os códigos dos participantes
 *    de uma despesa não podem se repetir, e o Set não aceita elementos duplicados.
 */
public class Planejamento implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TIPO_FIXA = "Fixa";
    public static final String TIPO_POR_PESSOA = "Por pessoa";

    private String nome;
    private Map<Integer, Participante> participantes;
    private List<Despesa> despesas;
    private int proximoIdDespesa;

    public Planejamento(String nome) {
        this.nome = nome;
        this.participantes = new TreeMap<Integer, Participante>();
        this.despesas = new ArrayList<Despesa>();
        this.proximoIdDespesa = 1;
    }

    public String getNome() {
        return nome;
    }

    // ------------------------------------------------------------------
    // Participantes
    // ------------------------------------------------------------------

    public void adicionarParticipante(int codigo, String nome, long orcamento) throws RegraNegocioException {
        if (codigo <= 0) {
            throw new RegraNegocioException("O código deve ser um número inteiro maior que zero.");
        }
        if (participantes.containsKey(codigo)) {
            throw new RegraNegocioException("Já existe um participante com o código " + codigo + ".");
        }
        validarNome(nome);
        validarOrcamento(orcamento);
        participantes.put(codigo, new Participante(codigo, nome.trim(), orcamento));
    }

    public void alterarParticipante(int codigo, String novoNome, long novoOrcamento) throws RegraNegocioException {
        Participante participante = buscarParticipanteObrigatorio(codigo);
        validarNome(novoNome);
        validarOrcamento(novoOrcamento);
        participante.setNome(novoNome.trim());
        participante.setOrcamento(novoOrcamento);
    }

    public void removerParticipante(int codigo) throws RegraNegocioException {
        Participante participante = buscarParticipanteObrigatorio(codigo);
        for (Despesa despesa : despesas) {
            if (despesa.envolve(participante)) {
                throw new RegraNegocioException("Não é possível excluir " + participante.getNome()
                        + ": ele(a) está vinculado(a) à despesa \"" + despesa.getDescricao() + "\".");
            }
        }
        participantes.remove(codigo);
    }

    /** Devolve o participante com o código informado, ou null se não existir. */
    public Participante buscarParticipante(int codigo) {
        return participantes.get(codigo);
    }

    /** Lista dos participantes em ordem crescente de código (cópia). */
    public List<Participante> getParticipantes() {
        return new ArrayList<Participante>(participantes.values());
    }

    // ------------------------------------------------------------------
    // Despesas
    // ------------------------------------------------------------------

    public Despesa adicionarDespesa(String descricao, long valor, String tipo, Set<Integer> codigos)
            throws RegraNegocioException {
        Despesa nova = criarDespesa(proximoIdDespesa, descricao, valor, tipo, codigos);
        despesas.add(nova);
        proximoIdDespesa++;
        return nova;
    }

    /** Edita uma despesa. O tipo também pode mudar, por isso o objeto é substituído na mesma posição. */
    public Despesa editarDespesa(int id, String descricao, long valor, String tipo, Set<Integer> codigos)
            throws RegraNegocioException {
        int posicao = posicaoDaDespesa(id);
        Despesa editada = criarDespesa(id, descricao, valor, tipo, codigos);
        despesas.set(posicao, editada);
        return editada;
    }

    public void removerDespesa(int id) throws RegraNegocioException {
        int posicao = posicaoDaDespesa(id);
        despesas.remove(posicao);
    }

    /** Devolve a despesa com o id informado, ou null se não existir. */
    public Despesa buscarDespesa(int id) {
        for (Despesa despesa : despesas) {
            if (despesa.getId() == id) {
                return despesa;
            }
        }
        return null;
    }

    /** Lista das despesas na ordem de cadastro (cópia). */
    public List<Despesa> getDespesas() {
        return new ArrayList<Despesa>(despesas);
    }

    // ------------------------------------------------------------------
    // Cálculos
    // ------------------------------------------------------------------

    /** Soma do custo de todas as despesas, em centavos. */
    public long getCustoTotal() {
        long total = 0;
        for (Despesa despesa : despesas) {
            total = total + despesa.getCustoTotal(); // polimorfismo: cada tipo calcula o seu
        }
        return total;
    }

    /** Total que o participante paga somando todas as despesas em que participa. */
    public long totalDe(Participante participante) {
        long total = 0;
        for (Despesa despesa : despesas) {
            total = total + despesa.valorDe(participante); // polimorfismo
        }
        return total;
    }

    /** Quanto o total passa do orçamento (zero se estiver dentro). Total igual ao limite está dentro. */
    public long excessoDe(Participante participante) {
        long excesso = totalDe(participante) - participante.getOrcamento();
        if (excesso > 0) {
            return excesso;
        }
        return 0;
    }

    public boolean estaDentroDoOrcamento(Participante participante) {
        return totalDe(participante) <= participante.getOrcamento();
    }

    // ------------------------------------------------------------------
    // Validações (métodos privados: só o próprio Planejamento usa)
    // ------------------------------------------------------------------

    private Despesa criarDespesa(int id, String descricao, long valor, String tipo, Set<Integer> codigos)
            throws RegraNegocioException {
        if (descricao == null || descricao.trim().length() == 0) {
            throw new RegraNegocioException("Informe a descrição da despesa.");
        }
        if (valor <= 0) {
            throw new RegraNegocioException("O valor da despesa deve ser maior que zero.");
        }
        if (codigos == null || codigos.isEmpty()) {
            throw new RegraNegocioException("Selecione pelo menos um participante para a despesa.");
        }

        // Monta a lista de participantes em ordem crescente de código.
        List<Participante> envolvidos = new ArrayList<Participante>();
        for (Participante participante : participantes.values()) {
            if (codigos.contains(participante.getCodigo())) {
                envolvidos.add(participante);
            }
        }
        if (envolvidos.size() != codigos.size()) {
            throw new RegraNegocioException("A despesa tem participante que não está cadastrado.");
        }

        if (TIPO_FIXA.equals(tipo)) {
            return new DespesaFixa(id, descricao.trim(), valor, envolvidos);
        } else if (TIPO_POR_PESSOA.equals(tipo)) {
            return new DespesaPorPessoa(id, descricao.trim(), valor, envolvidos);
        } else {
            throw new RegraNegocioException("Tipo de despesa inválido: " + tipo + ".");
        }
    }

    private int posicaoDaDespesa(int id) throws RegraNegocioException {
        for (int i = 0; i < despesas.size(); i++) {
            if (despesas.get(i).getId() == id) {
                return i;
            }
        }
        throw new RegraNegocioException("Despesa não encontrada.");
    }

    private Participante buscarParticipanteObrigatorio(int codigo) throws RegraNegocioException {
        Participante participante = participantes.get(codigo);
        if (participante == null) {
            throw new RegraNegocioException("Não existe participante com o código " + codigo + ".");
        }
        return participante;
    }

    private void validarNome(String nome) throws RegraNegocioException {
        if (nome == null || nome.trim().length() == 0) {
            throw new RegraNegocioException("Informe o nome do participante.");
        }
    }

    private void validarOrcamento(long orcamento) throws RegraNegocioException {
        if (orcamento < 0) {
            throw new RegraNegocioException("O orçamento deve ser maior ou igual a zero.");
        }
    }
}
