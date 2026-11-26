package cabenobolso.controller;

import java.util.Set;

import cabenobolso.model.Dinheiro;
import cabenobolso.model.Planejamento;
import cabenobolso.model.RegraNegocioException;
import cabenobolso.persistencia.Persistencia;
import cabenobolso.persistencia.PersistenciaException;
import cabenobolso.view.TelaPlanejamento;

/**
 * Controlador (o "C" do MVC).
 *
 * Recebe as ações da tela com os textos digitados, converte esses textos
 * (código, valores em reais) e encaminha para o modelo. Depois avisa a tela:
 *  - deu certo  -> tela.atualizar()
 *  - deu errado -> tela.mostrarErro(mensagem)
 *
 * O controlador não calcula nada e não desenha nada: quem calcula e valida
 * é o modelo (Planejamento) e quem mostra é a visão.
 */
public class PlanejamentoController {

    private Planejamento planejamento;
    private Persistencia persistencia;
    private TelaPlanejamento tela;

    public PlanejamentoController(Planejamento planejamento, Persistencia persistencia) {
        this.planejamento = planejamento;
        this.persistencia = persistencia;
    }

    public void setTela(TelaPlanejamento tela) {
        this.tela = tela;
    }

    public Planejamento getPlanejamento() {
        return planejamento;
    }

    // ------------------------------------------------------------------
    // Participantes
    // ------------------------------------------------------------------

    public boolean adicionarParticipante(String codigo, String nome, String orcamento) {
        try {
            planejamento.adicionarParticipante(converterCodigo(codigo), nome, Dinheiro.paraCentavos(orcamento));
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    public boolean alterarParticipante(String codigo, String nome, String orcamento) {
        try {
            planejamento.alterarParticipante(converterCodigo(codigo), nome, Dinheiro.paraCentavos(orcamento));
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    public boolean excluirParticipante(String codigo) {
        try {
            planejamento.removerParticipante(converterCodigo(codigo));
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Despesas
    // ------------------------------------------------------------------

    public boolean adicionarDespesa(String descricao, String valor, String tipo, Set<Integer> codigos) {
        try {
            planejamento.adicionarDespesa(descricao, Dinheiro.paraCentavos(valor), tipo, codigos);
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    public boolean editarDespesa(int id, String descricao, String valor, String tipo, Set<Integer> codigos) {
        try {
            planejamento.editarDespesa(id, descricao, Dinheiro.paraCentavos(valor), tipo, codigos);
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    public boolean excluirDespesa(int id) {
        try {
            planejamento.removerDespesa(id);
            tela.atualizar();
            return true;
        } catch (RegraNegocioException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Planejamento e arquivo
    // ------------------------------------------------------------------

    public void novoPlanejamento(String nome) {
        if (nome == null || nome.trim().length() == 0) {
            nome = "Novo planejamento";
        }
        planejamento = new Planejamento(nome.trim());
        tela.atualizar();
    }

    public boolean salvar(String caminho) {
        if (caminho == null || caminho.trim().length() == 0) {
            tela.mostrarErro("Informe o nome do arquivo.");
            return false;
        }
        try {
            persistencia.salvar(planejamento, caminho.trim());
            tela.mostrarMensagem("Planejamento salvo em \"" + caminho.trim() + "\".");
            return true;
        } catch (PersistenciaException e) {
            tela.mostrarErro(e.getMessage());
            return false;
        }
    }

    /**
     * Carrega o planejamento do arquivo. Só troca o planejamento em uso se a leitura
     * der certo; se falhar, o planejamento atual é preservado.
     */
    public boolean carregar(String caminho) {
        if (caminho == null || caminho.trim().length() == 0) {
            tela.mostrarErro("Informe o nome do arquivo.");
            return false;
        }
        try {
            Planejamento carregado = persistencia.carregar(caminho.trim());
            planejamento = carregado;
            tela.atualizar();
            tela.mostrarMensagem("Planejamento carregado de \"" + caminho.trim() + "\".");
            return true;
        } catch (PersistenciaException e) {
            tela.mostrarErro(e.getMessage() + "\nO planejamento atual foi mantido.");
            return false;
        }
    }

    // ------------------------------------------------------------------

    private int converterCodigo(String texto) throws RegraNegocioException {
        if (texto == null || texto.trim().length() == 0) {
            throw new RegraNegocioException("Informe o código do participante.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new RegraNegocioException("Código inválido: \"" + texto.trim() + "\". Use um número inteiro.");
        }
    }
}
