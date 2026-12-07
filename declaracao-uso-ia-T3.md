# Declaração de uso de inteligência artificial

UNIVALI
Disciplina Grafos, professora Fernanda Cunha
Trabalho T3, algoritmos genéticos aplicados ao problema do caixeiro viajante

Kauan Rocha Dalfovo
Gustavo Odilon

Data: 30/11/2026

## 1. Ferramenta utilizada

Claude (Anthropic), utilizado por meio do Claude Code.

## 2. O que foi feito pela dupla

Conforme o plano de ensino, a ferramenta foi usada como recurso complementar
e não substitui a nossa autoria. Coube à dupla:

- A estrutura de grafo sobre a qual este trabalho roda: as classes `Vertice`,
  `Aresta` e `Grafo`, com a representação por lista de adjacência e as
  operações de inserção, remoção e consulta. Esse código foi escrito por nós
  no T1, onde a autoria está declarada, e foi mantido aqui sem alteração de
  estrutura. O algoritmo genético consulta o grafo percorrendo a lista de
  adjacência, e não uma matriz.
- A definição do escopo do trabalho e a interpretação dos requisitos do
  enunciado.
- A escolha dos operadores entre as alternativas permitidas pelo enunciado:
  torneio no lugar da roleta e PMX no lugar do CX.
- A decisão de reaproveitar a ferramenta desenvolvida ao longo do semestre,
  em vez de fazer uma implementação separada, como o enunciado prefere.
- Decisões sobre a apresentação, como desenhar apenas as ligações da rota no
  resultado final e oferecer ao usuário a opção de encerrar a pergunta feita
  a cada geração.
- A revisão, a execução e a conferência do programa em relação a cada item
  do enunciado.
- O estudo do código entregue, de forma a responder pelos algoritmos e pelas
  decisões de implementação durante a defesa.

## 3. O que foi produzido com a ferramenta

- Leitura do grafo de 10 cidades a partir da figura do enunciado e montagem
  da lista de 21 ligações com seus custos.
- As classes `Individuo` e `AlgoritmoGenetico`, que concentram a
  representação do indivíduo, a seleção por torneio, o cruzamento PMX de
  dois pontos, a mutação por troca, a estratégia elitista e os critérios de
  parada.
- Integração na ferramenta do semestre: formulário de parâmetros, pergunta
  feita ao usuário no início de cada geração, relatório da execução e
  desenho da melhor rota com o custo em destaque.
- Enumeração exaustiva das rotas por força bruta, usada como gabarito para
  conferir o resultado do algoritmo genético.
- Medição do comportamento do algoritmo em 200 execuções por configuração,
  que identificou a convergência prematura da primeira versão e orientou os
  três ajustes registrados no README.
- Baterias de teste automatizadas, entre elas a verificação de que o PMX e a
  mutação nunca produzem rota inválida ao longo de 200 gerações.
- Comentários do código e documentação do projeto.

## 4. Etapas do trabalho em que foi utilizada

| Etapa | Uso da ferramenta |
|---|---|
| Leitura do enunciado e do grafo | extração das ligações e dos custos da figura |
| Planejamento | levantamento dos requisitos e das opções de cada operador |
| Implementação do algoritmo genético | produção do código |
| Integração na ferramenta do semestre | produção do código |
| Ajuste de parâmetros | medição e análise dos resultados |
| Testes e validação | produção das baterias de teste e do gabarito por força bruta |
| Documentação | produção dos comentários e documentos |

## 5. Observação

Esta declaração é apresentada espontaneamente, antes da avaliação.
Permanecemos à disposição para esclarecer qualquer ponto do código durante a
defesa.

Kauan Rocha Dalfovo

Gustavo Odilon
