package cabenobolso.model;

import java.io.Serializable;

/**
 * Pessoa que participa do planejamento.
 *
 * Encapsulamento: os atributos são privados. O código não muda depois de criado.
 * Nome e orçamento só podem ser alterados pela classe Planejamento
 * (os setters têm visibilidade de pacote, sem "public"), que valida os dados antes.
 */
public class Participante implements Serializable {

    private static final long serialVersionUID = 1L;

    private int codigo;
    private String nome;
    private long orcamento; // em centavos

    Participante(int codigo, String nome, long orcamento) {
        this.codigo = codigo;
        this.nome = nome;
        this.orcamento = orcamento;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public long getOrcamento() {
        return orcamento;
    }

    void setNome(String nome) {
        this.nome = nome;
    }

    void setOrcamento(long orcamento) {
        this.orcamento = orcamento;
    }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}
