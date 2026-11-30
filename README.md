# Teoria dos Grafos

Kauan Rocha Dalfovo
Gustavo Odilon


## Como executar

Abrir a pasta `Grafos` no IntelliJ e executar a classe `Main` (`src/Main.java`).

Pela linha de comando, a partir desta pasta:

```bash
java -jar Grafos.jar
```

Para compilar do fonte, a partir de `Grafos/src`:

```bash
javac -encoding UTF-8 -d ../out *.java && java -cp ../out Main
```

Requer Java 11 ou superior. O `Grafos.jar` entregue foi compilado para essa versão.

## Roteiro do T3, caixeiro viajante

1. Menu `Grafo`, `Carregar grafo do caixeiro viajante`. Carrega as 10 cidades e as 21
   ligações do enunciado, com o depósito na cidade 1.
2. Menu `Algoritmos`, `Caixeiro viajante: algoritmo genético`. Abre o formulário de
   parâmetros.
3. No início de cada geração o programa pergunta se os indivíduos e seus custos devem ser
   mostrados, com a opção de ver os 10 ou os 20 melhores.
4. Ao final, a melhor rota aparece desenhada, com o custo na legenda do desenho e o
   detalhamento dos trechos na área de saída.

O mesmo grafo também está em `exemplos/caixeiro-viajante.txt` e pode ser carregado por
`Grafo`, `Carregar grafo de arquivo`.

## Estrutura

| Arquivo | Conteúdo |
|---|---|
| `Vertice.java` | Vértice com identificador, lista de adjacência e coordenada geográfica |
| `Aresta.java` | Aresta/arco com identificador, extremidades e peso |
| `Grafo.java` | Grafo em lista de adjacência, operações e algoritmos sobre o grafo |
| `Individuo.java` | Um indivíduo do algoritmo genético, que é uma rota do caixeiro viajante |
| `AlgoritmoGenetico.java` | População, seleção, cruzamento, mutação, elitismo e parada |
| `PainelGrafo.java` | Desenho do grafo, das árvores, dos caminhos, das cores e da rota |
| `TelaPrincipal.java` | Janela com moldura, menu e visualização do grafo ativo |
| `ArquivoGrafo.java` | Leitura e gravação de grafo em arquivo de texto |
| `Main.java` | Ponto de entrada |

## Representação

Lista de adjacência. Cada `Vertice` guarda a lista das arestas/arcos incidentes sobre ele.
O `Grafo` mantém ainda a lista geral de arestas, usada para busca por identificador e pelo
algoritmo de Roy. O atributo `dirigido` define se o par (v, w) é ordenado (arco) ou não
ordenado (aresta).

Em grafo não dirigido a aresta é registrada na lista dos dois extremos. Em grafo dirigido o
arco é registrado apenas na lista do vértice de origem. O laço é registrado uma única vez.

O vértice pode guardar latitude e longitude. Sem elas o grafo funciona normalmente; com elas,
o A* passa a dispor de heurística.

## Operações e algoritmos

| Item | Implementação | Menu |
|---|---|---|
| Inserir vértice isolado | `Grafo.inserirVertice` | Operações |
| Inserir aresta/arco | `Grafo.inserirAresta` | Operações |
| Remover vértice e suas ligações | `Grafo.removerVertice` | Operações |
| Remover aresta/arco | `Grafo.removerAresta` | Operações |
| Verificar adjacência | `Grafo.saoAdjacentes` | Operações |
| Valor da aresta/arco | `Grafo.retornarValorAresta` | Operações |
| Extremidades da aresta/arco | `Grafo.formatarExtremidades` | Operações |
| Prim e custo da AGM | `Grafo.prim` | Algoritmos |
| Busca em profundidade guiada | `Grafo.buscaEmProfundidade` | Algoritmos |
| Roy, componentes conexas e fortemente conexas | `Grafo.royComponentes` | Algoritmos |
| DSATUR, coloração do grafo | `Grafo.dsatur` | Algoritmos |
| A*, caminho mínimo | `Grafo.aEstrela` | Algoritmos |
| Caixeiro viajante por algoritmo genético | `AlgoritmoGenetico` | Algoritmos |
| Ligação entre dois vértices, pela lista de adjacência | `Grafo.arestaEntre` | usada pelo AG |
| Testar vários grafos por arquivo | `ArquivoGrafo` | Grafo |

## Caixeiro viajante por algoritmo genético

O problema é sair do depósito, visitar cada uma das demais cidades uma única vez e voltar ao
depósito pelo menor custo possível.

### Representação do indivíduo

Cada indivíduo é uma rota. O cromossomo guarda apenas as cidades intermediárias, na ordem de
visita, porque o depósito é sempre o primeiro e sempre o último. Guardar só o miolo tem duas
vantagens: o cromossomo continua sendo uma permutação, que é o que o PMX e a mutação sabem
manipular, e o depósito não corre o risco de ser trocado de lugar por um cruzamento.

A rota `1,2,3,4,9,10,14,13,8,12,1` é guardada como `[2, 3, 4, 9, 10, 14, 13, 8, 12]`.

### Rotas impossíveis

O grafo é esparso: das 45 ligações possíveis entre 10 cidades, apenas 21 existem. Por isso o
enunciado manda aceitar rotas impossíveis como indivíduos válidos, dando às ligações
inexistentes um custo muito alto.

O custo é aplicado por ligação faltante, e não por rota. Essa distinção é obrigatória aqui.
Conferimos por enumeração exaustiva das 362880 permutações que apenas 80 delas formam rota
viável, ou seja 0,022 por cento. Uma população inicial sorteada de 300 indivíduos não tem
nenhuma rota possível. Se toda rota impossível recebesse o mesmo custo infinito, a população
inteira empataria, o torneio viraria sorteio puro e a busca não sairia do lugar. Penalizando
por ligação, uma rota com quatro ligações faltando fica melhor que uma com cinco, e o
algoritmo tem por onde descer até zero.

O valor da penalidade é calculado, não fixado: número de cidades vezes o maior peso do grafo,
mais um. Assim qualquer rota com uma ligação faltando perde para qualquer rota completa. No
grafo do trabalho isso dá 561, contra um custo máximo de 334 entre as rotas completas.

### Operadores

| Operador | Escolha | Onde |
|---|---|---|
| Seleção para cruzamento | torneio de 2 | `AlgoritmoGenetico.torneio` |
| Cruzamento | PMX com 2 pontos de corte sorteados | `AlgoritmoGenetico.pmx` |
| Mutação | troca de duas posições da rota | `AlgoritmoGenetico.mutar` |
| Seleção para a nova população | elitista | `AlgoritmoGenetico.novaGeracao` |

O torneio foi escolhido no lugar da roleta porque não depende da escala dos custos. Como as
rotas impossíveis recebem penalidade alta, os custos da população inicial variam muito, e a
roleta daria a quase toda a população uma fatia parecida.

O PMX copia o trecho entre os dois cortes do primeiro pai e preenche o resto com o segundo
pai. Quando um gene do segundo pai já apareceu no trecho copiado, o PMX localiza a posição
desse gene dentro do trecho do primeiro pai e troca pelo gene que o segundo pai tem naquela
mesma posição, repetindo até cair num gene livre. É essa correção que garante que o filho
continue sendo uma permutação, isto é, uma rota que visita cada cidade exatamente uma vez.

### Parâmetros

| Parâmetro | Limite do enunciado | Padrão do programa |
|---|---|---|
| Tamanho da população | mínimo 100 | 300 |
| Intervalo de geração, percentual substituído | não fixado | 80 |
| Taxa de cruzamento | 60 a 80 por cento | 70 |
| Taxa de mutação | 0,5 a 1 por cento | 1 |
| Máximo de gerações | mínimo 50 | 50 |

Os limites são conferidos antes de a busca começar. O intervalo de geração define quantos
indivíduos são substituídos; o restante são os melhores, que passam direto para a geração
seguinte. Mesmo com intervalo de 100 por cento, um indivíduo sempre sobrevive, senão não
haveria elitismo.

A taxa de mutação vale por gene, e não por indivíduo, que é como a taxa de mutação é definida
na literatura de algoritmos genéticos.

### Critério de parada

Os dois critérios do enunciado estão implementados e a busca para no primeiro que ocorrer:

- convergência, quando 80 por cento da população repete exatamente a mesma rota;
- número máximo de gerações, caso em que o programa oferece continuar por mais 20.

### Ajustes feitos por medição

A primeira versão convergia cedo demais: parava em média na geração 12 e encontrava a melhor
rota em apenas 17 por cento das execuções, com 18 por cento das execuções terminando sem
nenhuma rota possível. Medindo 200 execuções por configuração, três correções resolveram:

| Correção | Efeito |
|---|---|
| Elitismo pulando rotas repetidas, para não encher a população de clones | maior ganho isolado |
| Torneio de 2 em vez de 3, reduzindo a pressão de seleção | cerca de 15 pontos |
| Mutação aplicada por gene em vez de por indivíduo | cerca de 10 pontos |

Resultado atual, em 200 execuções com os parâmetros padrão:

| População | Rota possível encontrada | Rota ótima encontrada | Custo médio |
|---|---|---|---|
| 100, o mínimo do enunciado | 100 por cento | 63 por cento | 254,9 |
| 300, o padrão | 100 por cento | 96 por cento | 249,6 |

Aumentar o número de gerações quase não altera esses números: o que falta numa população
pequena é variedade, e variedade perdida não volta com mais gerações.

### Conferência contra o ótimo exato

Com 10 cidades existem 181440 rotas distintas, o que permite enumerar todas e obter o ótimo
exato por força bruta, para servir de gabarito. O ótimo do grafo do trabalho é 249, pela rota
`1,2,3,4,9,10,14,13,8,12,1`, e é único a menos do sentido de percurso.

A rota `1,2,3,4,9,10,14,13,12,8,1`, usada como exemplo no enunciado, é viável e custa 254,
ficando em segundo lugar. A diferença está nas três últimas ligações.

## Algoritmo A*

Cada vértice é avaliado por f(n) igual a g(n) mais h(n). O g(n) é o custo real percorrido
desde a origem, somando os pesos das arestas, que no mapa do Paraná são quilômetros de
estrada. O h(n) é a distância em linha reta até o destino, pela fórmula de Haversine sobre
as coordenadas geográficas.

A lista aberta é uma fila de prioridade ordenada por f(n) e a lista fechada é a lista dos
vértices já resolvidos, que também registra a ordem de expansão mostrada na tela.

Como a distância em linha reta nunca é maior que a distância por estrada, h(n) jamais
superestima o que falta. A heurística é admissível e o A* devolve o caminho de menor custo.
Em grafo sem coordenadas h(n) vale zero e o algoritmo se comporta como o de Dijkstra.

A tabela h(n) é montada em relação à cidade de destino escolhida e aparece na área de saída
a cada execução.

## Algoritmo DSATUR

A cada passo escolhe o vértice ainda não colorido com maior grau de saturação, que é o número
de cores distintas já presentes entre os seus vizinhos, desempata pelo maior grau dentro do
subgrafo ainda não colorido, e atribui a menor cor que nenhum vizinho esteja usando.

A coloração ignora o sentido dos arcos, porque dois vértices ligados precisam de cores
diferentes em qualquer direção, e ignora laços, já que um vértice não pode ter cor diferente
de si mesmo.

DSATUR é heurística: não garante o número cromático mínimo em qualquer grafo, mas é exato
para grafos bipartidos e acerta nos casos pequenos. Após colorir, o programa confere e
informa na tela se a coloração é própria, isto é, se nenhuma aresta liga dois vértices da
mesma cor.

## Coordenadas geográficas

As latitudes e longitudes das 12 cidades são as das sedes municipais, conforme o IBGE,
Estrutura Territorial, Localidades:

https://www.ibge.gov.br/geociencias/organizacao-do-territorio/estrutura-territorial/27385-localidades.html

Conferência feita: em todas as 14 estradas do mapa, a distância em linha reta calculada por
Haversine ficou entre 71 e 92 por cento da distância por estrada, sempre menor, o que
confirma a admissibilidade da heurística.

## Arquivos de grafo

A pasta `exemplos` traz quatro arquivos prontos:

| Arquivo | Conteúdo |
|---|---|
| `caixeiro-viajante.txt` | o grafo do T3, 10 cidades e 21 ligações, depósito na cidade 1 |
| `mapa-parana.txt` | o mapa do T2, 12 cidades e 14 estradas, com coordenadas |
| `coloracao-roda.txt` | roda W5, número cromático conhecido: 4 cores |
| `coloracao-completo.txt` | grafo completo K5, número cromático conhecido: 5 cores |

Formato, uma linha por item, campos separados por ponto e vírgula:

```
# comentário, e linha em branco também é ignorada
NAO_DIRIGIDO
V;Curitiba;-25.4133;-49.2679
V;Toledo
A;e1;Curitiba;Toledo;114
```

A coordenada do vértice é opcional. Aceita vírgula ou ponto como separador decimal. Erro de
formato informa a linha em que ocorreu.

## Outras decisões de implementação

O resultado de cada algoritmo é mostrado no próprio painel do grafo ativo, limitando as
ligações desenhadas e realçando o subconjunto relevante. Limpar destaques, no menu Exibição,
devolve o desenho ao estado original.

No resultado do caixeiro viajante apenas as ligações da rota são desenhadas. Com as 21
ligações do grafo na tela o ciclo ficaria ilegível, e o que o enunciado pede é mostrar a
rota. O custo vai para a legenda, escrita sobre o desenho.

O Prim não pede vértice inicial, porque a árvore geradora mínima é propriedade do grafo e o
custo total não depende de onde a construção começa.

A busca em profundidade é guiada: recebe o vértice de saída e o de chegada e para assim que
alcança o destino.

Roy é aplicado como fecho transitivo, também conhecido como Roy-Warshall, sobre a matriz
booleana de adjacência.

No desenho, o identificador do vértice fica sempre abaixo do círculo, o laço aparece como um
círculo acima do vértice, e em grafo dirigido a reta é deslocada para a lateral, de modo que
o arco de ida e o de volta entre o mesmo par não se sobreponham.
