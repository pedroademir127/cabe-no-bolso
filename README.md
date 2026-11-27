# Cabe no bolso: planejador de despesas compartilhadas

Atividade final de Programação Orientada a Objetos (N685, UNIFOR).

Aplicação Java com interface gráfica em Swing para planejar um passeio em grupo: cadastra participantes com orçamento, registra despesas fixas (divididas entre os selecionados) e por pessoa (cada selecionado paga o valor), calcula o total de cada um, indica quem passou do orçamento e salva/recupera o planejamento em arquivo.

## Requisitos

- JDK 17 ou mais recente (testado com OpenJDK 21).
- Nenhuma biblioteca externa.

Para conferir a versão instalada:

```
java -version
javac -version
```

## Organização das pastas

```
cabe-no-bolso/
├── src/cabenobolso/
│   ├── App.java                      ponto de entrada (liga modelo, controlador e tela)
│   ├── model/                        MODELO: dados, cálculos e validações
│   │   ├── Planejamento.java
│   │   ├── Participante.java
│   │   ├── Despesa.java              classe abstrata
│   │   ├── DespesaFixa.java          subclasse: divide o valor
│   │   ├── DespesaPorPessoa.java     subclasse: cobra o valor de cada um
│   │   ├── Dinheiro.java             conversão texto <-> centavos
│   │   ├── Simulador.java            objetivo extra: busca de alternativas
│   │   ├── ResultadoSimulacao.java   resultado da simulação (não altera o original)
│   │   └── RegraNegocioException.java
│   ├── controller/                   CONTROLADOR: recebe as ações da tela e chama o modelo
│   │   └── PlanejamentoController.java
│   ├── view/                         VISÃO: janelas e painéis Swing
│   │   ├── TelaPlanejamento.java     interface usada pelo controlador
│   │   ├── JanelaPrincipal.java
│   │   ├── PainelParticipantes.java
│   │   ├── PainelDespesas.java
│   │   └── PainelResumo.java
│   └── persistencia/                 salvar e carregar em arquivo
│       ├── Persistencia.java         interface (contrato salvar/carregar)
│       ├── PersistenciaArquivo.java  implementação com serialização de objetos
│       └── PersistenciaException.java
├── test/cabenobolso/
│   └── TestesPlanejamento.java       testes automatizados da seção 4
├── dados/
│   ├── passeio_turma.dat             caso de referência salvo (pode ser carregado na aplicação)
│   ├── passeio_turma_simulador.dat   caso de referência do simulador (seção 7)
│   └── ida_a_praia.dat               cenário próprio (passeio de praia com 4 participantes)
└── docs/
    ├── diagrama_classes.png          diagrama de classes UML
    └── diagrama_classes.dot          fonte do diagrama (Graphviz)
```

## Como compilar e executar

Abra um terminal na pasta `cabe-no-bolso`.

**Windows (PowerShell ou CMD):**

```
mkdir out
javac -encoding UTF-8 -d out src\cabenobolso\*.java src\cabenobolso\model\*.java src\cabenobolso\controller\*.java src\cabenobolso\view\*.java src\cabenobolso\persistencia\*.java
java -cp out cabenobolso.App
```

**Linux ou macOS:**

```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out cabenobolso.App
```

Também é possível abrir a pasta no VS Code (com o "Extension Pack for Java") e executar a classe `App`.

## Como usar

1. **Participantes:** informe código, nome e orçamento e clique em *Adicionar*. Para alterar, selecione na lista, clique em *Editar selecionado*, mude nome ou orçamento e clique em *Salvar alteração*.
2. **Despesas:** informe descrição, valor, tipo (*Fixa* ou *Por pessoa*), marque os participantes envolvidos e clique em *Adicionar*. Para editar ou excluir, selecione na lista.
3. **Resumo:** mostra o valor de cada pessoa em cada despesa, o total individual, o orçamento, a situação (dentro ou quanto excede) e o custo total.
4. **Salvar / Carregar:** informe o nome do arquivo (padrão `planejamento.dat`). Para ver o caso de referência pronto, clique em *Carregar* e digite `dados/passeio_turma.dat`.

5. **Simulador (objetivo extra):** na tela de despesas, marque cada despesa como *Essencial* ou *Opcional* (com prioridade inteira maior que zero). Na tela *Simulador*, clique em *Simular alternativas*. Para ver o caso da proposta, carregue `dados/passeio_turma_simulador.dat`.

Valores podem ser digitados como `90`, `90,00` ou `90.00`.

## Como reproduzir os testes

Os testes cobrem o caso principal e os seis testes adicionais da seção 4 da proposta, sem biblioteca externa. Cada verificação mostra `OK` ou `FALHOU`.

**Windows:**

```
javac -encoding UTF-8 -d out src\cabenobolso\*.java src\cabenobolso\model\*.java src\cabenobolso\controller\*.java src\cabenobolso\view\*.java src\cabenobolso\persistencia\*.java test\cabenobolso\*.java
chcp 65001
java -Dstdout.encoding=UTF-8 -cp out cabenobolso.TestesPlanejamento
```

**Linux ou macOS:**

```
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out cabenobolso.TestesPlanejamento
```

Resultado esperado na última linha: `Resultado: 90 verificações OK, 0 falharam.` Os testes também regravam os arquivos `dados/passeio_turma.dat` e `dados/passeio_turma_simulador.dat`.

| Cenário | Resultado esperado |
|---|---|
| Caso principal | Ana R$ 75,00, Bruno R$ 60,00, Carla R$ 75,00; total R$ 210,00; Ana e Carla excedem R$ 5,00; Bruno dentro (igual ao orçamento) |
| Centavos no rateio | Fixa de R$ 100,00 para os códigos 1, 2 e 3: R$ 33,34, R$ 33,33 e R$ 33,33 |
| Entrada ou vínculo inválido | Despesa sem participantes, valor negativo ou campo vazio é recusada com mensagem, sem alterar os dados |
| Alteração de orçamento | Orçamento de Ana em R$ 80,00: custo continua R$ 75,00, agora dentro do limite |
| Exclusão de despesa | Sem a atividade recreativa: R$ 60,00 por pessoa e R$ 180,00 no total |
| Salvar e reiniciar | Dados, vínculos e resultados recuperados, sem duplicar registros |
| Simulador: caso de referência | Transporte e almoço essenciais; atividade (prioridade 3) e sobremesa (prioridade 1) opcionais: retira a sobremesa; Ana e Carla R$ 65,00, Bruno R$ 50,00, total R$ 180,00; original preservado |
| Simulador: sem solução | Orçamento de Ana em R$ 40,00: essenciais custam R$ 50,00, sem solução, excesso de R$ 10,00 |
| Simulador: validações | Opcional com prioridade zero recusada; mais de 10 opcionais recusado; classificação recuperada após salvar |
| Problema no arquivo | Arquivo ausente ou inválido gera mensagem; o planejamento em uso é preservado; é possível iniciar um planejamento vazio |

## Principais decisões

- **Centavos em `long`:** evita erros de arredondamento de `double`. Na despesa fixa, a sobra da divisão é distribuída de 1 em 1 centavo em ordem crescente de código.
- **Coleções:** `TreeMap<Integer, Participante>` (código único e ordem crescente, usada no rateio); `ArrayList<Despesa>` (ordem de cadastro e acesso por posição); `TreeSet<Integer>` para os participantes de uma despesa (sem repetição).
- **Polimorfismo:** o planejamento soma `despesa.valorDe(p)` e `despesa.getCustoTotal()` usando referências do tipo `Despesa`; cada subclasse faz o próprio cálculo.
- **Interface de persistência:** o controlador usa apenas `Persistencia`; `PersistenciaArquivo` implementa com `ObjectOutputStream`/`ObjectInputStream`. As classes do modelo são `Serializable` e têm `serialVersionUID`.
- **Validação antes de alterar:** o modelo verifica tudo antes de mudar o estado; em caso de erro lança `RegraNegocioException` e os dados ficam como estavam.

## Objetivo extra: simulador de alternativas

O `Simulador` mantém todas as despesas essenciais e testa todas as combinações das opcionais (no máximo 10, ou seja, até 1024 combinações). Cada combinação é um número de 0 a 2^n − 1, em que o bit *i* ligado significa que a opcional *i* fica. Para cada combinação, soma os valores de cada participante e confere os orçamentos; entre as que cabem, guarda a de maior soma de prioridades (num empate, fica a primeira encontrada). Como testa todas, a resposta tem sempre a prioridade máxima. Se só as essenciais já passam do orçamento de alguém, informa o excesso e que não há solução. O resultado fica em um objeto `ResultadoSimulacao`, e o planejamento original não é alterado.

Arquivos salvos antes do simulador continuam abrindo: as despesas antigas são lidas como essenciais.
