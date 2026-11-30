import java.util.ArrayList;
import java.util.List;

/**
 Um indivíduo da população do algoritmo genético: uma rota do caixeiro
 viajante.

 O cromossomo é a lista das cidades intermediárias, na ordem em que são
 visitadas. O depósito não entra na lista porque ele é sempre o primeiro e
 sempre o último da rota. Guardar só o miolo tem duas vantagens: o
 cromossomo continua sendo uma permutação, que é o que os operadores PMX e
 mutação sabem manipular, e o depósito não corre o risco de ser trocado de
 lugar por um cruzamento.

 Exemplo: a rota 1,2,3,4,9,10,14,13,8,12,1 é guardada como
 [2, 3, 4, 9, 10, 14, 13, 8, 12], com o depósito 1 implícito nas pontas.
 */
public class Individuo {

    /** Cromossomo: as cidades intermediárias na ordem de visita. */
    private final List<Vertice> rota;

    /** Custo total da rota, já com a penalidade das ligações inexistentes. */
    private double custo;

    /** Quantas ligações da rota não existem no grafo. Zero indica rota viável. */
    private int ligacoesInexistentes;

    public Individuo(List<Vertice> rota) {
        this.rota = rota;
    }

    /**
     Calcula o custo da rota fechada depósito -> cidades -> depósito.

     O enunciado manda aceitar rotas impossíveis como indivíduos válidos,
     dando às ligações inexistentes um custo muito alto. É o que acontece
     aqui: quando não existe aresta entre duas cidades consecutivas, a
     penalidade entra no lugar do peso e a ligação é contada.

     Isso é essencial neste grafo. Das 362880 permutações possíveis, só 80
     formam rota viável, ou seja 0,02 por cento. A população inicial
     aleatória é inteiramente inviável, então o algoritmo precisa conseguir
     ordenar rotas ruins entre si. Penalizando por ligação, e não por rota,
     uma rota com quatro ligações faltando fica melhor que uma com cinco, e
     o algoritmo tem um caminho para descer até zero.
     */
    public void avaliar(Grafo grafo, Vertice deposito, double penalidade) {
        custo = 0;
        ligacoesInexistentes = 0;

        Vertice anterior = deposito;
        for (int i = 0; i < rota.size(); i++) {
            custo += custoDoTrecho(grafo, anterior, rota.get(i), penalidade);
            anterior = rota.get(i);
        }
        // Volta ao depósito, que fecha o ciclo.
        custo += custoDoTrecho(grafo, anterior, deposito, penalidade);
    }

    private double custoDoTrecho(Grafo grafo, Vertice de, Vertice para, double penalidade) {
        Aresta ligacao = grafo.arestaEntre(de, para);
        if (ligacao == null) {
            ligacoesInexistentes++;
            return penalidade;
        }
        return ligacao.getPeso();
    }

    public List<Vertice> getRota() {
        return rota;
    }

    public double getCusto() {
        return custo;
    }

    public int getLigacoesInexistentes() {
        return ligacoesInexistentes;
    }

    /** Rota viável é a que usa apenas ligações que existem no grafo. */
    public boolean isViavel() {
        return ligacoesInexistentes == 0;
    }

    /** Cópia independente, para o filho não compartilhar a lista do pai. */
    public Individuo copiar() {
        return new Individuo(new ArrayList<>(rota));
    }

    /** A rota completa, com o depósito no começo e no fim. */
    public List<Vertice> rotaCompleta(Vertice deposito) {
        List<Vertice> completa = new ArrayList<>();
        completa.add(deposito);
        completa.addAll(rota);
        completa.add(deposito);
        return completa;
    }

    /**
     As arestas percorridas pela rota, para o desenho na tela. Trecho sem
     ligação no grafo não tem aresta para desenhar e por isso é omitido.
     */
    public List<Aresta> arestasDaRota(Grafo grafo, Vertice deposito) {
        List<Aresta> arestas = new ArrayList<>();
        List<Vertice> completa = rotaCompleta(deposito);

        for (int i = 0; i < completa.size() - 1; i++) {
            Aresta a = grafo.arestaEntre(completa.get(i), completa.get(i + 1));
            if (a != null) {
                arestas.add(a);
            }
        }
        return arestas;
    }

    /** A rota no formato do enunciado, por exemplo 1,2,3,4,9,10,14,13,8,12,1. */
    public String formatarRota(Vertice deposito) {
        String texto = "";
        for (Vertice v : rotaCompleta(deposito)) {
            texto += (texto.isEmpty() ? "" : ",") + v.getId();
        }
        return texto;
    }

    /**
     Verdadeiro quando os dois indivíduos representam a mesma rota.
     Usado pelo critério de parada por convergência, que precisa contar
     quantos indivíduos da população repetem a melhor solução.
     */
    public boolean mesmaRota(Individuo outro) {
        if (rota.size() != outro.rota.size()) {
            return false;
        }
        for (int i = 0; i < rota.size(); i++) {
            if (rota.get(i) != outro.rota.get(i)) {
                return false;
            }
        }
        return true;
    }
}
