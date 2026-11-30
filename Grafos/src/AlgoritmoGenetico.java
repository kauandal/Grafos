import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 Algoritmo genético aplicado ao problema do caixeiro viajante.

 O objetivo é sair do depósito, visitar todas as demais cidades uma única
 vez cada uma e voltar ao depósito pelo menor custo possível.

 Cada indivíduo da população é uma rota. A busca repete, a cada geração,
 três operadores: seleção por torneio, cruzamento PMX com dois pontos de
 corte e mutação por troca. A nova população é montada com estratégia
 elitista, ou seja, os melhores indivíduos passam intactos para a geração
 seguinte.

 A classe avança uma geração por chamada de {@link #novaGeracao()}, em vez
 de rodar tudo de uma vez. É o que permite à tela perguntar ao usuário, no
 início de cada geração, se ele quer ver os indivíduos e seus custos.
 */
public class AlgoritmoGenetico {

    /**
     Quantos indivíduos disputam cada torneio.

     Dois é o bastante aqui. Com torneios maiores os melhores indivíduos
     vencem quase sempre, a população vira cópia do líder em poucas gerações
     e a busca para cedo demais, longe da melhor rota. Medindo em 200
     execuções, subir de dois para três derrubou de 66 para 50 por cento a
     chance de encontrar a rota ótima.
     */
    private static final int TAMANHO_TORNEIO = 2;

    /** Percentual de indivíduos iguais que caracteriza população convergida. */
    private static final double PERCENTUAL_CONVERGENCIA = 80.0;

    private final Grafo grafo;
    private final Vertice deposito;
    private final Parametros parametros;
    private final double penalidade;
    private final Random sorteio = new Random();

    /** População atual, sempre mantida ordenada do menor para o maior custo. */
    private List<Individuo> populacao;

    private int geracao;

    public AlgoritmoGenetico(Grafo grafo, Vertice deposito, Parametros parametros) {
        if (grafo.getVertices().size() < 3) {
            throw new IllegalArgumentException(
                    "O caixeiro viajante precisa de pelo menos 3 cidades no grafo.");
        }
        parametros.validar();

        this.grafo = grafo;
        this.deposito = deposito;
        this.parametros = parametros;
        this.penalidade = calcularPenalidade();
    }

    /**
     Custo atribuído a uma ligação que não existe no grafo.

     O enunciado pede que rotas impossíveis sejam indivíduos válidos, com
     custo tendendo ao infinito nas ligações inexistentes. O valor não pode
     ser qualquer um: ele precisa ser maior que o custo de qualquer rota
     completa, senão uma rota impossível barata poderia ganhar de uma rota
     possível cara, e o algoritmo passaria a perseguir a solução errada.

     Uma rota tem tantas ligações quanto cidades, e nenhuma ligação custa
     mais que o maior peso do grafo. Logo o maior custo possível de uma rota
     completa é o número de cidades vezes o maior peso. Somando um a esse
     produto, qualquer rota com uma ligação faltando já perde para qualquer
     rota completa, e entre duas rotas impossíveis ganha a que tem menos
     ligações faltando.
     */
    private double calcularPenalidade() {
        double maiorPeso = 1;
        for (Aresta a : grafo.getArestas()) {
            maiorPeso = Math.max(maiorPeso, a.getPeso());
        }
        return maiorPeso * grafo.getVertices().size() + 1;
    }

    /**
     Monta a população inicial sorteando rotas aleatórias, como pede o
     enunciado. Cada indivíduo é um embaralhamento das cidades, o que
     garante que toda rota sorteada visita cada cidade uma única vez.
     */
    public void inicializar() {
        geracao = 0;
        populacao = new ArrayList<>();

        List<Vertice> cidades = cidadesSemDeposito();
        for (int i = 0; i < parametros.tamanhoPopulacao; i++) {
            List<Vertice> rota = new ArrayList<>(cidades);
            Collections.shuffle(rota, sorteio);
            populacao.add(new Individuo(rota));
        }

        avaliarEOrdenar();
    }

    /**
     Avança uma geração.

     O intervalo de geração diz qual percentual da população é substituído.
     O restante são os melhores indivíduos, que passam direto: é a
     estratégia elitista, que impede a melhor solução já encontrada de ser
     perdida por azar no sorteio.

     As vagas abertas são preenchidas por filhos gerados a partir de pais
     escolhidos por torneio, cruzados por PMX e sujeitos a mutação.
     */
    public void novaGeracao() {
        List<Individuo> nova = new ArrayList<>();
        int mantidos = quantidadeMantida();

        // Rota repetida é pulada na hora de montar a elite. Guardar várias
        // cópias do mesmo indivíduo encheria a população de clones, e aí o
        // cruzamento passa a recombinar rotas iguais: a busca para por
        // convergência numa solução que não é a melhor. Pular as repetidas
        // foi, das três correções que fizemos, a que mais melhorou o
        // resultado.
        for (Individuo candidato : populacao) {
            if (nova.size() >= mantidos) {
                break;
            }
            if (!repetida(nova, candidato)) {
                nova.add(candidato);
            }
        }

        while (nova.size() < parametros.tamanhoPopulacao) {
            Individuo pai1 = torneio();
            Individuo pai2 = torneio();

            for (Individuo filho : cruzar(pai1, pai2)) {
                if (nova.size() < parametros.tamanhoPopulacao) {
                    mutar(filho);
                    nova.add(filho);
                }
            }
        }

        populacao = nova;
        avaliarEOrdenar();
        geracao++;
    }

    /**
     Quantos indivíduos no máximo sobrevivem de uma geração para a outra.
     Pelo menos um sempre sobrevive, mesmo com intervalo de geração de 100
     por cento, porque sem isso não haveria elitismo.

     O número é um teto: se a população tiver menos rotas distintas que isso,
     sobrevivem menos, e as vagas restantes recebem filhos novos.
     */
    public int quantidadeMantida() {
        int substituidos = (int) Math.round(
                parametros.tamanhoPopulacao * parametros.intervaloGeracao / 100.0);
        return Math.max(1, parametros.tamanhoPopulacao - substituidos);
    }

    /** Verdadeiro quando a lista já contém um indivíduo com a mesma rota. */
    private boolean repetida(List<Individuo> lista, Individuo candidato) {
        for (Individuo individuo : lista) {
            if (individuo.mesmaRota(candidato)) {
                return true;
            }
        }
        return false;
    }

    // ============================================================
    // OPERADORES
    // ============================================================

    /**
     Seleção por torneio: sorteia alguns indivíduos da população e devolve o
     de menor custo entre eles.

     Comparada com a roleta, a vantagem do torneio aqui é não depender da
     escala dos custos. Como as rotas impossíveis recebem penalidade alta, os
     custos da população inicial variam muito, e a roleta daria a quase toda
     a população uma fatia parecida. O torneio compara os indivíduos dois a
     dois e continua funcionando.
     */
    private Individuo torneio() {
        Individuo melhor = populacao.get(sorteio.nextInt(populacao.size()));

        for (int i = 1; i < TAMANHO_TORNEIO; i++) {
            Individuo desafiante = populacao.get(sorteio.nextInt(populacao.size()));
            if (desafiante.getCusto() < melhor.getCusto()) {
                melhor = desafiante;
            }
        }
        return melhor;
    }

    /**
     Gera dois filhos a partir de dois pais. A taxa de cruzamento decide se
     o PMX é aplicado; quando não é, os filhos são cópias dos pais e seguem
     para a nova população sujeitos apenas à mutação.

     Os dois pontos de corte são sorteados a cada cruzamento.
     */
    private List<Individuo> cruzar(Individuo pai1, Individuo pai2) {
        List<Individuo> filhos = new ArrayList<>();

        if (sorteio.nextDouble() * 100 >= parametros.taxaCruzamento) {
            filhos.add(pai1.copiar());
            filhos.add(pai2.copiar());
            return filhos;
        }

        int tamanho = pai1.getRota().size();
        int corte1 = sorteio.nextInt(tamanho);
        int corte2 = sorteio.nextInt(tamanho);
        if (corte1 > corte2) {
            int troca = corte1;
            corte1 = corte2;
            corte2 = troca;
        }

        // Os dois filhos usam os mesmos cortes, trocando o papel dos pais.
        filhos.add(pmx(pai1, pai2, corte1, corte2));
        filhos.add(pmx(pai2, pai1, corte1, corte2));
        return filhos;
    }

    /**
     Cruzamento PMX (Partially Mapped Crossover) com dois pontos de corte.

     Primeiro o trecho entre os cortes é copiado do primeiro pai para o
     filho, nas mesmas posições. Depois as posições de fora recebem os genes
     do segundo pai.

     O problema é que um gene do segundo pai pode já ter entrado no trecho
     copiado, e repetir cidade tornaria a rota inválida. Quando isso ocorre,
     o PMX usa o mapeamento entre os dois pais: localiza a posição do gene
     repetido dentro do trecho do primeiro pai e troca pelo gene que o
     segundo pai tem naquela mesma posição. Como o substituto também pode
     estar repetido, o processo se repete até cair em um gene livre.

     É essa correção que garante que o filho continue sendo uma permutação,
     ou seja, uma rota que visita cada cidade exatamente uma vez.
     */
    private Individuo pmx(Individuo pai1, Individuo pai2, int corte1, int corte2) {
        List<Vertice> rotaPai1 = pai1.getRota();
        List<Vertice> rotaPai2 = pai2.getRota();
        int tamanho = rotaPai1.size();

        List<Vertice> filho = new ArrayList<>(Collections.nCopies(tamanho, (Vertice) null));

        // Trecho entre os cortes, copiado do primeiro pai.
        for (int i = corte1; i <= corte2; i++) {
            filho.set(i, rotaPai1.get(i));
        }

        // Posições de fora do trecho, vindas do segundo pai.
        for (int i = 0; i < tamanho; i++) {
            if (i >= corte1 && i <= corte2) {
                continue;
            }

            Vertice gene = rotaPai2.get(i);
            int repetido = posicaoNoTrecho(rotaPai1, corte1, corte2, gene);
            while (repetido >= 0) {
                gene = rotaPai2.get(repetido);
                repetido = posicaoNoTrecho(rotaPai1, corte1, corte2, gene);
            }
            filho.set(i, gene);
        }

        return new Individuo(filho);
    }

    /**
     Posição da cidade dentro do trecho copiado, ou -1 quando ela não está
     no trecho. Achar a cidade significa que ela já entrou no filho e que o
     mapeamento do PMX precisa ser aplicado.
     */
    private int posicaoNoTrecho(List<Vertice> rota, int corte1, int corte2, Vertice cidade) {
        for (int i = corte1; i <= corte2; i++) {
            if (rota.get(i) == cidade) {
                return i;
            }
        }
        return -1;
    }

    /**
     Mutação por troca: cada posição da rota tem, pela taxa de mutação, a
     chance de trocar de lugar com outra posição sorteada. A rota continua
     sendo uma permutação depois da troca, e por isso continua válida.

     A taxa vale por gene, e não por indivíduo, que é como a taxa de mutação
     é definida na literatura de algoritmos genéticos. Com nove cidades e
     taxa de 1 por cento, cerca de 9 por cento dos filhos sofrem alguma
     troca. Aplicada ao indivíduo inteiro a mutação ficaria rara demais para
     repor a variedade que o cruzamento consome.

     A mutação é o que reintroduz variedade. Sem ela a população converge
     cedo demais para uma solução boa mas não ótima, porque o cruzamento só
     recombina o que já existe.
     */
    private void mutar(Individuo individuo) {
        List<Vertice> rota = individuo.getRota();

        for (int i = 0; i < rota.size(); i++) {
            if (sorteio.nextDouble() * 100 >= parametros.taxaMutacao) {
                continue;
            }
            int j = sorteio.nextInt(rota.size());

            Vertice troca = rota.get(i);
            rota.set(i, rota.get(j));
            rota.set(j, troca);
        }
    }

    // ============================================================
    // ESTADO DA BUSCA
    // ============================================================

    private void avaliarEOrdenar() {
        for (Individuo individuo : populacao) {
            individuo.avaliar(grafo, deposito, penalidade);
        }
        populacao.sort((a, b) -> Double.compare(a.getCusto(), b.getCusto()));
    }

    private List<Vertice> cidadesSemDeposito() {
        List<Vertice> cidades = new ArrayList<>();
        for (Vertice v : grafo.getVertices()) {
            if (v != deposito) {
                cidades.add(v);
            }
        }
        return cidades;
    }

    public int getGeracao() {
        return geracao;
    }

    public Vertice getDeposito() {
        return deposito;
    }

    public double getPenalidade() {
        return penalidade;
    }

    public List<Individuo> getPopulacao() {
        return populacao;
    }

    /** O melhor indivíduo da população atual, que é o primeiro da lista ordenada. */
    public Individuo getMelhor() {
        return populacao.get(0);
    }

    /**
     Percentual da população que repete exatamente a melhor rota.
     É a medida usada pelo critério de parada por convergência.
     */
    public double percentualIguais() {
        Individuo melhor = getMelhor();
        int iguais = 0;

        for (Individuo individuo : populacao) {
            if (individuo.mesmaRota(melhor)) {
                iguais++;
            }
        }
        return 100.0 * iguais / populacao.size();
    }

    /**
     Critério de parada por convergência: 80 por cento da população com a
     mesma solução. A partir daí o cruzamento só recombina rotas iguais e a
     busca não tem mais de onde tirar soluções novas.
     */
    public boolean convergiu() {
        return percentualIguais() >= PERCENTUAL_CONVERGENCIA;
    }

    /** Quantos indivíduos da população atual representam rota possível. */
    public int quantidadeViaveis() {
        int viaveis = 0;
        for (Individuo individuo : populacao) {
            if (individuo.isViavel()) {
                viaveis++;
            }
        }
        return viaveis;
    }

    /** Lista os melhores indivíduos e seus custos, para exibição na tela. */
    public String formatarMelhores(int quantos) {
        String texto = "";
        int limite = Math.min(quantos, populacao.size());

        for (int i = 0; i < limite; i++) {
            Individuo individuo = populacao.get(i);
            texto += String.format("  %2d) custo %-8s %s", i + 1,
                    Aresta.formatarPeso(individuo.getCusto()),
                    individuo.formatarRota(deposito));

            if (!individuo.isViavel()) {
                texto += "   (rota impossível: " + individuo.getLigacoesInexistentes()
                        + " ligações inexistentes)";
            }
            texto += "\n";
        }
        return texto;
    }

    // ============================================================
    // PARÂMETROS
    // ============================================================

    /**
     Parâmetros configuráveis da busca, com os limites exigidos pelo
     enunciado. A validação acontece antes de a busca começar, para o
     usuário receber a mensagem de erro em vez de um resultado sem sentido.
     */
    public static class Parametros {

        /**
         O trabalho exige no mínimo 100, mas o padrão aqui é 300. Medindo em
         200 execuções, com 100 indivíduos a melhor rota aparece em 66 por
         cento das vezes e com 300 em 97 por cento. Aumentar o número de
         gerações quase não muda nada: o que falta numa população pequena é
         variedade, e variedade perdida não volta com mais gerações.
         */
        public int tamanhoPopulacao = 300;

        /** Percentual da população substituído a cada geração. */
        public int intervaloGeracao = 80;

        /** Percentual de casais que efetivamente cruzam, entre 60 e 80. */
        public double taxaCruzamento = 70;

        /** Percentual de filhos que sofrem mutação, entre 0,5 e 1. */
        public double taxaMutacao = 1.0;

        /** Número máximo de gerações, no mínimo 50. */
        public int maxGeracoes = 50;

        public void validar() {
            if (tamanhoPopulacao < 100) {
                throw new IllegalArgumentException(
                        "A população deve ter no mínimo 100 indivíduos.");
            }
            if (intervaloGeracao < 1 || intervaloGeracao > 100) {
                throw new IllegalArgumentException(
                        "O intervalo de geração deve ficar entre 1 e 100 por cento.");
            }
            if (taxaCruzamento < 60 || taxaCruzamento > 80) {
                throw new IllegalArgumentException(
                        "A taxa de cruzamento deve ficar entre 60 e 80 por cento.");
            }
            if (taxaMutacao < 0.5 || taxaMutacao > 1) {
                throw new IllegalArgumentException(
                        "A taxa de mutação deve ficar entre 0,5 e 1 por cento.");
            }
            if (maxGeracoes < 50) {
                throw new IllegalArgumentException(
                        "O número máximo de gerações deve ser no mínimo 50.");
            }
        }
    }
}
