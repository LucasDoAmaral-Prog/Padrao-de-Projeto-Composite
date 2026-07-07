# Padrão Composite — Reforma Hospitalar

Este projeto é um exemplo guiado em Java do padrão de projeto **Composite**, aplicado ao acompanhamento hierárquico do orçamento e do avanço de uma reforma hospitalar.

O objetivo é demonstrar um problema realista de projeto de software: uma obra é formada por partes menores, como projeto, pacotes de trabalho e serviços finais. Mesmo assim, o sistema precisa consultar os mesmos indicadores em qualquer nível da estrutura.

## Problema abordado

O cenário representa a reforma da ala cirúrgica de um hospital municipal. A obra possui serviços de elétrica, climatização e acessibilidade, organizados em uma hierarquia:

```text
Projeto
└── Pacotes de trabalho
    └── Serviços executáveis
```

Sem um padrão adequado, o código tende a tratar cada tipo da árvore separadamente. A versão inicial, em `BeforeComposite.java`, mostra esse problema usando:

- `Object` para representar itens genéricos;
- `List<Object>` para guardar filhos;
- `instanceof` para descobrir o tipo real em tempo de execução;
- percursos repetidos para calcular os indicadores.

Esse desenho funciona para um exemplo pequeno, mas fica difícil de manter quando novos tipos, níveis ou regras de cálculo são adicionados.

## Padrão escolhido

- **Nome:** Composite
- **Categoria:** Estrutural
- **Intenção:** permitir que objetos individuais e composições de objetos sejam tratados de forma uniforme.

Neste projeto, tanto um serviço simples quanto um pacote composto respondem ao mesmo contrato: gerar um `BudgetSnapshot` com os indicadores do orçamento.

## Como o Composite foi aplicado

O padrão foi aplicado criando uma interface comum chamada `BudgetComponent`.

Os principais participantes são:

| Participante | Classe/arquivo | Papel no projeto |
| --- | --- | --- |
| Component | `BudgetComponent.java` | Define o contrato comum para serviços e pacotes. |
| Leaf | `ServiceItem.java` | Representa um serviço final da obra, sem filhos. |
| Composite | `WorkPackage.java` | Representa pacotes que podem conter outros componentes. |
| Client | `Main.java` | Usa a árvore pelo contrato `BudgetComponent`, sem depender dos tipos concretos. |
| Resultado | `BudgetSnapshot.java` | Guarda PV, AC, EV, avanço, variação de custo e CPI. |

Com isso, o código deixa de perguntar “qual é o tipo deste objeto?” e passa a pedir para cada objeto executar sua própria responsabilidade.

## Entradas do sistema

O sistema não lê dados pelo teclado. As entradas estão fixas em `HospitalRenovationScenario.java`, para que a demonstração seja sempre reproduzível.

Os códigos usados no cenário são:

| Código | Significado |
| --- | --- |
| `ELE` | Serviços de elétrica |
| `CLIM` | Serviços de climatização |
| `ACESS` | Serviços de acessibilidade |

Exemplo:

```text
ELE-01 = primeiro serviço da área elétrica
CLIM-01 = primeiro serviço da área de climatização
ACESS-01 = primeiro serviço de acessibilidade
```

Cada serviço possui quantidade planejada, quantidade executada, custo unitário e custo real. A partir disso, o sistema calcula:

| Sigla | Significado |
| --- | --- |
| PV | Custo planejado |
| AC | Custo realizado |
| EV | Valor agregado, ou seja, valor do trabalho concluído |
| CV | Variação de custo: EV - AC |
| CPI | Índice de desempenho de custo: EV / AC |

## Resultado esperado

Ao executar o projeto, o programa compara a versão antes do padrão com a versão refatorada usando Composite.

O resultado final preservado é:

```text
PV Total: R$ 848.600,00
AC Total: R$ 524.000,00
EV Total: R$ 459.100,00
Avanço: 54,1%
CPI: 0,876
```

A validação principal é que a versão inicial e a versão com Composite retornam os mesmos valores de PV, AC e EV. A diferença está na qualidade do projeto do código.

## Como executar

Requisito: **JDK 17 ou superior**.

No PowerShell, execute:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\run.ps1
```

O script `run.ps1` compila todos os arquivos `.java` da pasta `src` e executa a classe `Main`.

Também é possível executar manualmente:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build src\*.java
java "-Dfile.encoding=UTF-8" -cp build Main
```

## Estrutura do projeto

```text
src/
  BeforeComposite.java              versão inicial, antes da aplicação do padrão
  BudgetComponent.java              interface comum do Composite
  ServiceItem.java                  serviço final da obra
  WorkPackage.java                  pacote composto por outros componentes
  BudgetSnapshot.java               resultado dos cálculos
  HospitalRenovationScenario.java   entradas fixas e montagem da árvore
  Money.java                        apoio para cálculo e formatação monetária
  Main.java                         execução, comparação e impressão no terminal

scripts/
  run.ps1                           compila e executa o projeto

entrega/
  resumo-composite.tex              resumo em LaTeX para gerar o PDF final
  composite-uml.puml                diagrama UML em PlantUML
  composite-uml.png                 imagem do diagrama UML
  composite-apresentacao.pdf        material visual da apresentação, se utilizado
```

A pasta `build/`, quando existir, contém apenas arquivos compilados (`.class`) gerados pela execução do projeto. Ela não é necessária para entender o código-fonte.

## Comparação da refatoração

| Aspecto | Antes | Depois com Composite |
| --- | --- | --- |
| Tipo usado na árvore | `Object` | `BudgetComponent` |
| Verificação de tipo | `instanceof` | Polimorfismo |
| Estrutura dos filhos | `List<Object>` | `List<BudgetComponent>` |
| Cálculos | Percursos repetidos | `snapshot()` recursivo |
| Manutenção | Regras espalhadas | Responsabilidade concentrada em cada classe |
| Extensão | Novo tipo exige alterar cálculos existentes | Novo componente implementa o contrato comum |

## Benefícios e cuidados

O Composite melhora:

- baixo acoplamento;
- alta coesão;
- flexibilidade;
- extensibilidade;
- facilidade de manutenção.

O padrão deve ser usado com cuidado quando não existe uma hierarquia real no domínio, quando há risco de ciclos na árvore ou quando a interface comum fica genérica demais.

## Divisão do vídeo

O vídeo foi organizado em quatro blocos equilibrados:

| Integrante | Parte principal |
| --- | --- |
| Rafael | Introdução, contexto do problema e visão geral do sistema. |
| João Pedro | Entradas do cenário, indicadores e problema da versão inicial. |
| Silva Correia | Explicação do Composite, participantes do padrão e UML. |
| Lucas | Execução do código, uso do `run.ps1`, leitura do terminal, comparação e fechamento. |

Essa divisão permite apresentar o exemplo completo em até 10 minutos, mantendo a demonstração prática como centro da explicação.

## Observação

Os valores usados no cenário são sintéticos e têm finalidade acadêmica. Eles foram criados para demonstrar o padrão Composite em um problema realista de software, não para representar um orçamento oficial de obra pública.
