package cabenobolso;

import java.io.File;
import java.io.FileWriter;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import cabenobolso.controller.PlanejamentoController;
import cabenobolso.model.Despesa;
import cabenobolso.model.Dinheiro;
import cabenobolso.model.Participante;
import cabenobolso.model.Planejamento;
import cabenobolso.model.RegraNegocioException;
import cabenobolso.model.ResultadoSimulacao;
import cabenobolso.model.Simulador;
import cabenobolso.persistencia.Persistencia;
import cabenobolso.persistencia.PersistenciaArquivo;
import cabenobolso.persistencia.PersistenciaException;
import cabenobolso.view.TelaPlanejamento;

/**
 * Testes automatizados dos resultados obrigatórios (seção 4 da proposta).
 * Não usa biblioteca externa: cada verificação imprime OK ou FALHOU e,
 * no final, o total. Para rodar, veja o README.
 *
 * Também gera o arquivo de exemplo dados/passeio_turma.dat com o caso principal.
 */
public class TestesPlanejamento {

    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) throws Exception {
        testeCasoPrincipal();
        testeCentavosNoRateio();
        testeEntradasInvalidas();
        testeAlteracaoDeOrcamento();
        testeExclusaoDeDespesa();
        testeEdicaoDeDespesa();
        testeExclusaoDeParticipanteVinculado();
        testeSalvarEReiniciar();
        testeProblemaNoArquivo();
        testeSimuladorCasoReferencia();
        testeSimuladorSemSolucao();
        testeSimuladorValidacoes();
        gerarArquivoDeExemplo();

        System.out.println();
        System.out.println("Resultado: " + aprovados + " verificações OK, " + reprovados + " falharam.");
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------
    // Caso de referência: passeio da turma
    // ------------------------------------------------------------------

    static Planejamento criarCasoPrincipal() throws RegraNegocioException {
        Planejamento p = new Planejamento("Passeio da turma");
        p.adicionarParticipante(1, "Ana", 7000);
        p.adicionarParticipante(2, "Bruno", 6000);
        p.adicionarParticipante(3, "Carla", 7000);
        p.adicionarDespesa("Transporte", 9000, Planejamento.TIPO_FIXA, codigos(1, 2, 3));
        p.adicionarDespesa("Almoço", 2000, Planejamento.TIPO_POR_PESSOA, codigos(1, 2, 3));
        p.adicionarDespesa("Atividade recreativa", 3000, Planejamento.TIPO_FIXA, codigos(1, 3));
        p.adicionarDespesa("Sobremesa", 1000, Planejamento.TIPO_POR_PESSOA, codigos(1, 2, 3));
        return p;
    }

    static void testeCasoPrincipal() throws RegraNegocioException {
        titulo("Caso principal (passeio da turma)");
        Planejamento p = criarCasoPrincipal();
        Participante ana = p.buscarParticipante(1);
        Participante bruno = p.buscarParticipante(2);
        Participante carla = p.buscarParticipante(3);
        List<Despesa> d = p.getDespesas();

        // Tabela de valores esperados por participante (em centavos)
        long[][] esperado = {
            { 3000, 2000, 1500, 1000 }, // Ana
            { 3000, 2000, 0, 1000 },    // Bruno
            { 3000, 2000, 1500, 1000 }  // Carla
        };
        Participante[] pessoas = { ana, bruno, carla };
        for (int i = 0; i < pessoas.length; i++) {
            for (int j = 0; j < d.size(); j++) {
                verificar(pessoas[i].getNome() + " em " + d.get(j).getDescricao(),
                        esperado[i][j], d.get(j).valorDe(pessoas[i]));
            }
        }
        verificar("Total Ana", 7500, p.totalDe(ana));
        verificar("Total Bruno", 6000, p.totalDe(bruno));
        verificar("Total Carla", 7500, p.totalDe(carla));
        verificar("Custo total", 21000, p.getCustoTotal());
        verificar("Ana excede em R$ 5,00", 500, p.excessoDe(ana));
        verificar("Carla excede em R$ 5,00", 500, p.excessoDe(carla));
        verificar("Bruno dentro (total igual ao orçamento)", true, p.estaDentroDoOrcamento(bruno));
        verificar("Ana fora do orçamento", false, p.estaDentroDoOrcamento(ana));
    }

    // ------------------------------------------------------------------
    // Testes adicionais
    // ------------------------------------------------------------------

    static void testeCentavosNoRateio() throws RegraNegocioException {
        titulo("Centavos no rateio");
        Planejamento p = new Planejamento("Centavos");
        p.adicionarParticipante(3, "Carla", 100000);
        p.adicionarParticipante(1, "Ana", 100000);
        p.adicionarParticipante(2, "Bruno", 100000);
        Despesa fixa = p.adicionarDespesa("Teste R$ 100,00", 10000, Planejamento.TIPO_FIXA, codigos(3, 1, 2));
        verificar("Código 1 paga R$ 33,34", 3334, fixa.valorDe(p.buscarParticipante(1)));
        verificar("Código 2 paga R$ 33,33", 3333, fixa.valorDe(p.buscarParticipante(2)));
        verificar("Código 3 paga R$ 33,33", 3333, fixa.valorDe(p.buscarParticipante(3)));
        long soma = fixa.valorDe(p.buscarParticipante(1)) + fixa.valorDe(p.buscarParticipante(2))
                + fixa.valorDe(p.buscarParticipante(3));
        verificar("Soma igual a R$ 100,00", 10000, soma);
    }

    static void testeEntradasInvalidas() throws RegraNegocioException {
        titulo("Entrada ou vínculo inválido (estado não muda)");
        Planejamento p = criarCasoPrincipal();
        int despesasAntes = p.getDespesas().size();
        long custoAntes = p.getCustoTotal();

        verificarErro("Despesa sem participantes", p, "Lanche", 1000, Planejamento.TIPO_FIXA, new TreeSet<Integer>());
        verificarErro("Despesa com valor negativo", p, "Lanche", -1000, Planejamento.TIPO_FIXA, codigos(1, 2));
        verificarErro("Despesa com valor zero", p, "Lanche", 0, Planejamento.TIPO_FIXA, codigos(1, 2));
        verificarErro("Despesa com descrição vazia", p, "   ", 1000, Planejamento.TIPO_FIXA, codigos(1, 2));
        verificarErro("Despesa com participante não cadastrado", p, "Lanche", 1000, Planejamento.TIPO_FIXA,
                codigos(1, 9));

        try {
            p.adicionarParticipante(1, "Outra Ana", 5000);
            falhou("Código duplicado deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Código duplicado recusado: " + e.getMessage());
        }
        try {
            p.adicionarParticipante(4, "", 5000);
            falhou("Nome vazio deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Nome vazio recusado: " + e.getMessage());
        }
        try {
            p.adicionarParticipante(4, "Davi", -100);
            falhou("Orçamento negativo deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Orçamento negativo recusado: " + e.getMessage());
        }
        try {
            Dinheiro.paraCentavos("abc");
            falhou("Valor \"abc\" deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Valor \"abc\" recusado: " + e.getMessage());
        }
        try {
            Dinheiro.paraCentavos("");
            falhou("Valor vazio deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Valor vazio recusado: " + e.getMessage());
        }

        verificar("Quantidade de despesas não mudou", despesasAntes, p.getDespesas().size());
        verificar("Quantidade de participantes não mudou", 3, p.getParticipantes().size());
        verificar("Custo total não mudou", custoAntes, p.getCustoTotal());

        // Pelo controlador (como a tela faz): texto inválido gera mensagem e não altera nada
        TelaFalsa tela = new TelaFalsa();
        PlanejamentoController c = new PlanejamentoController(p, new PersistenciaArquivo());
        c.setTela(tela);
        boolean aceito = c.adicionarDespesa("Lanche", "-10,00", Planejamento.TIPO_FIXA, codigos(1));
        verificar("Controlador recusa valor negativo", false, aceito);
        verificar("Controlador mostrou mensagem de erro", true, tela.ultimoErro != null);
        verificar("Custo total continua o mesmo", custoAntes, p.getCustoTotal());
    }

    static void testeAlteracaoDeOrcamento() throws RegraNegocioException {
        titulo("Alteração de orçamento");
        Planejamento p = criarCasoPrincipal();
        p.alterarParticipante(1, "Ana", 8000);
        Participante ana = p.buscarParticipante(1);
        verificar("Custo de Ana continua R$ 75,00", 7500, p.totalDe(ana));
        verificar("Ana agora dentro do orçamento", true, p.estaDentroDoOrcamento(ana));
        verificar("Excesso de Ana é zero", 0, p.excessoDe(ana));
    }

    static void testeExclusaoDeDespesa() throws RegraNegocioException {
        titulo("Exclusão de despesa");
        Planejamento p = criarCasoPrincipal();
        Despesa atividade = null;
        for (Despesa d : p.getDespesas()) {
            if (d.getDescricao().equals("Atividade recreativa")) {
                atividade = d;
            }
        }
        p.removerDespesa(atividade.getId());
        for (Participante pessoa : p.getParticipantes()) {
            verificar("Total de " + pessoa.getNome() + " = R$ 60,00", 6000, p.totalDe(pessoa));
        }
        verificar("Custo total = R$ 180,00", 18000, p.getCustoTotal());
    }

    static void testeEdicaoDeDespesa() throws RegraNegocioException {
        titulo("Edição de despesa (troca de tipo recalcula)");
        Planejamento p = criarCasoPrincipal();
        Despesa transporte = p.getDespesas().get(0);
        p.editarDespesa(transporte.getId(), "Transporte", 9000, Planejamento.TIPO_POR_PESSOA, codigos(1, 2, 3));
        verificar("Transporte por pessoa: custo R$ 270,00", 27000, p.getDespesas().get(0).getCustoTotal());
        verificar("Custo total recalculado = R$ 390,00", 39000, p.getCustoTotal());
        verificar("Despesa continua na mesma posição", transporte.getId(), p.getDespesas().get(0).getId());
    }

    static void testeExclusaoDeParticipanteVinculado() throws RegraNegocioException {
        titulo("Exclusão de participante com despesa vinculada");
        Planejamento p = criarCasoPrincipal();
        try {
            p.removerParticipante(2);
            falhou("Bruno não deveria ser excluído");
        } catch (RegraNegocioException e) {
            ok("Exclusão impedida: " + e.getMessage());
        }
        verificar("Bruno continua cadastrado", true, p.buscarParticipante(2) != null);

        p.adicionarParticipante(4, "Davi", 5000);
        p.removerParticipante(4);
        verificar("Participante sem despesas pode ser excluído", true, p.buscarParticipante(4) == null);
    }

    static void testeSalvarEReiniciar() throws Exception {
        titulo("Salvar e reiniciar");
        Persistencia persistencia = new PersistenciaArquivo();
        File arquivo = File.createTempFile("cabenobolso", ".dat");
        arquivo.deleteOnExit();

        Planejamento original = criarCasoPrincipal();
        persistencia.salvar(original, arquivo.getPath());
        Planejamento carregado = persistencia.carregar(arquivo.getPath());

        verificar("Nome recuperado", "Passeio da turma", carregado.getNome());
        verificar("3 participantes (sem duplicar)", 3, carregado.getParticipantes().size());
        verificar("4 despesas (sem duplicar)", 4, carregado.getDespesas().size());
        verificar("Custo total recuperado", 21000, carregado.getCustoTotal());
        verificar("Total de Ana recuperado", 7500, carregado.totalDe(carregado.buscarParticipante(1)));

        // Vínculos: a despesa aponta para o MESMO objeto participante do planejamento
        Despesa transporte = carregado.getDespesas().get(0);
        boolean mesmoObjeto = transporte.getParticipantes().get(0) == carregado.buscarParticipante(1);
        verificar("Vínculo despesa-participante preservado (mesmo objeto)", true, mesmoObjeto);

        // Alterar o nome depois de carregar reflete nas despesas
        carregado.alterarParticipante(1, "Ana Maria", 7000);
        verificar("Alteração reflete na despesa", "Ana Maria", transporte.getParticipantes().get(0).getNome());

        // Salvar de novo e carregar de novo não duplica nada
        persistencia.salvar(carregado, arquivo.getPath());
        Planejamento deNovo = persistencia.carregar(arquivo.getPath());
        verificar("Segunda carga: 3 participantes", 3, deNovo.getParticipantes().size());
        verificar("Segunda carga: 4 despesas", 4, deNovo.getDespesas().size());
    }

    static void testeProblemaNoArquivo() throws Exception {
        titulo("Problema no arquivo");
        Persistencia persistencia = new PersistenciaArquivo();

        try {
            persistencia.carregar("arquivo_que_nao_existe.dat");
            falhou("Arquivo ausente deveria gerar erro");
        } catch (PersistenciaException e) {
            ok("Arquivo ausente: " + e.getMessage());
        }

        File invalido = File.createTempFile("invalido", ".dat");
        invalido.deleteOnExit();
        FileWriter escritor = new FileWriter(invalido);
        escritor.write("isto não é um planejamento");
        escritor.close();
        try {
            persistencia.carregar(invalido.getPath());
            falhou("Arquivo inválido deveria gerar erro");
        } catch (PersistenciaException e) {
            ok("Arquivo inválido: " + e.getMessage());
        }

        // Pelo controlador: a falha preserva o planejamento em uso
        Planejamento emUso = criarCasoPrincipal();
        TelaFalsa tela = new TelaFalsa();
        PlanejamentoController c = new PlanejamentoController(emUso, persistencia);
        c.setTela(tela);
        boolean carregou = c.carregar(invalido.getPath());
        verificar("Carregamento falhou", false, carregou);
        verificar("Planejamento em uso foi preservado", true, c.getPlanejamento() == emUso);
        verificar("Mensagem de erro exibida", true, tela.ultimoErro != null);

        // Planejamento vazio
        c.novoPlanejamento("Vazio");
        verificar("Novo planejamento vazio: 0 participantes", 0, c.getPlanejamento().getParticipantes().size());
        verificar("Novo planejamento vazio: custo zero", 0, c.getPlanejamento().getCustoTotal());
    }

    // ------------------------------------------------------------------
    // Objetivo extra: simulador de alternativas
    // ------------------------------------------------------------------

    /** Caso da seção 7: transporte e almoço essenciais; atividade prioridade 3; sobremesa prioridade 1. */
    static Planejamento criarCasoSimulador() throws RegraNegocioException {
        Planejamento p = new Planejamento("Passeio da turma (simulador)");
        p.adicionarParticipante(1, "Ana", 7000);
        p.adicionarParticipante(2, "Bruno", 6000);
        p.adicionarParticipante(3, "Carla", 7000);
        p.adicionarDespesa("Transporte", 9000, Planejamento.TIPO_FIXA, codigos(1, 2, 3), false, 0);
        p.adicionarDespesa("Almoço", 2000, Planejamento.TIPO_POR_PESSOA, codigos(1, 2, 3), false, 0);
        p.adicionarDespesa("Atividade recreativa", 3000, Planejamento.TIPO_FIXA, codigos(1, 3), true, 3);
        p.adicionarDespesa("Sobremesa", 1000, Planejamento.TIPO_POR_PESSOA, codigos(1, 2, 3), true, 1);
        return p;
    }

    static void testeSimuladorCasoReferencia() throws RegraNegocioException {
        titulo("Simulador: caso de referência");
        Planejamento p = criarCasoSimulador();
        long custoAntes = p.getCustoTotal();
        ResultadoSimulacao r = new Simulador().simular(p);

        verificar("Existe solução", true, r.temSolucao());
        verificar("Soma de prioridades = 3", 3, r.getSomaPrioridades());
        verificar("Retirou só a sobremesa", "Sobremesa", nomes(r.getRetiradas()));
        verificar("Manteve transporte, almoço e atividade", "Transporte, Almoço, Atividade recreativa",
                nomes(r.getMantidas()));
        verificar("Ana R$ 65,00", 6500, r.totalDe(p.buscarParticipante(1)));
        verificar("Bruno R$ 50,00", 5000, r.totalDe(p.buscarParticipante(2)));
        verificar("Carla R$ 65,00", 6500, r.totalDe(p.buscarParticipante(3)));
        verificar("Custo total simulado R$ 180,00", 18000, r.getCustoTotal());

        // O original não muda
        verificar("Original continua com 4 despesas", 4, p.getDespesas().size());
        verificar("Original continua com custo R$ 210,00", custoAntes, p.getCustoTotal());
        verificar("Ana continua com R$ 75,00 no original", 7500, p.totalDe(p.buscarParticipante(1)));
    }

    static void testeSimuladorSemSolucao() throws RegraNegocioException {
        titulo("Simulador: sem solução (orçamento de Ana em R$ 40,00)");
        Planejamento p = criarCasoSimulador();
        p.alterarParticipante(1, "Ana", 4000);
        ResultadoSimulacao r = new Simulador().simular(p);

        verificar("Não existe solução", false, r.temSolucao());
        verificar("Essenciais de Ana custam R$ 50,00", 5000, r.totalDe(p.buscarParticipante(1)));
        verificar("Ana excede R$ 10,00 só com as essenciais", 1000, r.excessoDe(p.buscarParticipante(1)));
        verificar("Bruno não excede", 0, r.excessoDe(p.buscarParticipante(2)));
        verificar("Original preservado (4 despesas)", 4, p.getDespesas().size());
    }

    static void testeSimuladorValidacoes() throws RegraNegocioException {
        titulo("Simulador: validações e salvamento");
        Planejamento p = criarCasoSimulador();
        try {
            p.adicionarDespesa("Lanche", 500, Planejamento.TIPO_FIXA, codigos(1), true, 0);
            falhou("Opcional com prioridade zero deveria ser recusada");
        } catch (RegraNegocioException e) {
            ok("Opcional com prioridade zero recusada: " + e.getMessage());
        }

        Planejamento muitas = criarCasoSimulador();
        for (int i = 1; i <= 9; i++) {
            muitas.adicionarDespesa("Extra " + i, 100, Planejamento.TIPO_FIXA, codigos(1), true, 1);
        }
        try {
            new Simulador().simular(muitas); // 11 opcionais
            falhou("Mais de 10 opcionais deveria ser recusado");
        } catch (RegraNegocioException e) {
            ok("Mais de 10 opcionais recusado: " + e.getMessage());
        }

        // Classificação e prioridade sobrevivem ao salvar e carregar
        try {
            File arquivo = File.createTempFile("simulador", ".dat");
            arquivo.deleteOnExit();
            new PersistenciaArquivo().salvar(p, arquivo.getPath());
            Planejamento carregado = new PersistenciaArquivo().carregar(arquivo.getPath());
            Despesa atividade = carregado.getDespesas().get(2);
            verificar("Atividade continua opcional após carregar", true, atividade.isOpcional());
            verificar("Prioridade 3 recuperada", 3, atividade.getPrioridade());
            verificar("Simulação após carregar dá o mesmo resultado", 18000,
                    new Simulador().simular(carregado).getCustoTotal());
        } catch (Exception e) {
            falhou("Erro ao salvar/carregar: " + e.getMessage());
        }
    }

    static String nomes(List<Despesa> despesas) {
        String texto = "";
        for (Despesa d : despesas) {
            if (texto.length() > 0) {
                texto = texto + ", ";
            }
            texto = texto + d.getDescricao();
        }
        return texto;
    }

    static void gerarArquivoDeExemplo() throws RegraNegocioException, PersistenciaException {
        File pasta = new File("dados");
        if (!pasta.exists()) {
            pasta.mkdir();
        }
        new PersistenciaArquivo().salvar(criarCasoPrincipal(), "dados/passeio_turma.dat");
        new PersistenciaArquivo().salvar(criarCasoSimulador(), "dados/passeio_turma_simulador.dat");
        System.out.println();
        System.out.println("Arquivos de exemplo gerados: dados/passeio_turma.dat e dados/passeio_turma_simulador.dat");
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    static Set<Integer> codigos(int... valores) {
        Set<Integer> conjunto = new TreeSet<Integer>();
        for (int v : valores) {
            conjunto.add(v);
        }
        return conjunto;
    }

    static void verificarErro(String nome, Planejamento p, String descricao, long valor, String tipo,
            Set<Integer> codigos) {
        try {
            p.adicionarDespesa(descricao, valor, tipo, codigos);
            falhou(nome + " deveria ser recusada");
        } catch (RegraNegocioException e) {
            ok(nome + " recusada: " + e.getMessage());
        }
    }

    static void verificar(String nome, long esperado, long obtido) {
        if (esperado == obtido) {
            ok(nome + " -> " + obtido);
        } else {
            falhou(nome + " -> esperado " + esperado + ", obtido " + obtido);
        }
    }

    static void verificar(String nome, boolean esperado, boolean obtido) {
        if (esperado == obtido) {
            ok(nome);
        } else {
            falhou(nome + " -> esperado " + esperado + ", obtido " + obtido);
        }
    }

    static void verificar(String nome, String esperado, String obtido) {
        if (esperado.equals(obtido)) {
            ok(nome + " -> " + obtido);
        } else {
            falhou(nome + " -> esperado \"" + esperado + "\", obtido \"" + obtido + "\"");
        }
    }

    static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    static void ok(String texto) {
        aprovados++;
        System.out.println("  OK      " + texto);
    }

    static void falhou(String texto) {
        reprovados++;
        System.out.println("  FALHOU  " + texto);
    }

    /** Tela "de mentira" para testar o controlador sem abrir janelas. */
    static class TelaFalsa implements TelaPlanejamento {
        String ultimoErro;
        String ultimaMensagem;

        public void atualizar() {
        }

        public void mostrarErro(String mensagem) {
            ultimoErro = mensagem;
        }

        public void mostrarMensagem(String mensagem) {
            ultimaMensagem = mensagem;
        }
    }
}
