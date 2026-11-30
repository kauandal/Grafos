import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Janela principal: menu com todas as operações, desenho do grafo ativo
 * e área de texto com o resultado de cada operação.
 */
public class TelaPrincipal extends JFrame {

    private Grafo grafo = new Grafo(false);
    private final PainelGrafo painel = new PainelGrafo(grafo);
    private final JTextArea saida = new JTextArea();
    private final JLabel status = new JLabel();

    public TelaPrincipal() {
        super("Teoria dos Grafos - Kauan Rocha Dalfovo e Gustavo Odilon");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setJMenuBar(montarMenu());
        montarTela();
        carregarExemplo(false);
        setSize(1000, 720);
        setLocationRelativeTo(null);
    }

    private void montarTela() {
        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JScrollPane rolagem = new JScrollPane(saida);
        rolagem.setBorder(BorderFactory.createTitledBorder("Saída das operações"));
        rolagem.setPreferredSize(new Dimension(980, 210));

        JPanel desenho = new JPanel(new BorderLayout());
        desenho.setBorder(BorderFactory.createTitledBorder("Grafo ativo"));
        desenho.add(painel, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        conteudo.add(desenho, BorderLayout.CENTER);
        conteudo.add(rolagem, BorderLayout.SOUTH);
        conteudo.add(status, BorderLayout.NORTH);
        setContentPane(conteudo);
    }

    private JMenuBar montarMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu grafoMenu = new JMenu("Grafo");
        grafoMenu.add(item("Novo grafo não dirigido", e -> novo(false)));
        grafoMenu.add(item("Novo grafo dirigido", e -> novo(true)));
        grafoMenu.add(item("Carregar exemplo não dirigido", e -> carregarExemplo(false)));
        grafoMenu.add(item("Carregar exemplo dirigido", e -> carregarExemplo(true)));
        grafoMenu.add(item("Carregar mapa do Paraná", e -> carregarMapaParana()));
        grafoMenu.add(item("Carregar grafo do caixeiro viajante", e -> carregarCaixeiroViajante()));
        grafoMenu.addSeparator();
        grafoMenu.add(item("Carregar grafo de arquivo", e -> carregarDeArquivo()));
        grafoMenu.add(item("Salvar grafo em arquivo", e -> salvarEmArquivo()));
        grafoMenu.addSeparator();
        grafoMenu.add(item("Lista de adjacência", e -> imprimir(grafo.formatarGrafo())));
        grafoMenu.add(item("Sair", e -> dispose()));

        JMenu op = new JMenu("Operações");
        op.add(item("Inserir vértice isolado", e -> inserirVertice()));
        op.add(item("Inserir aresta/arco", e -> inserirAresta()));
        op.add(item("Remover vértice", e -> removerVertice()));
        op.add(item("Remover aresta/arco", e -> removerAresta()));
        op.addSeparator();
        op.add(item("Verificar adjacência", e -> adjacencia()));
        op.add(item("Peso da aresta/arco", e -> peso()));
        op.add(item("Extremidades da aresta/arco", e -> extremidades()));

        JMenu alg = new JMenu("Algoritmos");
        alg.add(item("Prim: árvore geradora mínima", e -> prim()));
        alg.add(item("Busca em profundidade guiada", e -> busca()));
        alg.add(item("Roy: componentes conexas", e -> roy()));
        alg.addSeparator();
        alg.add(item("DSATUR: coloração do grafo", e -> dsatur()));
        alg.add(item("A*: caminho mínimo", e -> aEstrela()));
        alg.add(item("Caixeiro viajante: algoritmo genético", e -> caixeiroViajante()));

        JMenu exibir = new JMenu("Exibição");
        exibir.add(item("Limpar destaques", e -> painel.limpar()));
        exibir.add(item("Limpar saída", e -> saida.setText("")));

        barra.add(grafoMenu);
        barra.add(op);
        barra.add(alg);
        barra.add(exibir);
        return barra;
    }

    private JMenuItem item(String texto, ActionListener acao) {
        JMenuItem mi = new JMenuItem(texto);
        mi.addActionListener(acao);
        return mi;
    }

    // ============================================================
    // GRAFO
    // ============================================================

    private void novo(boolean dirigido) {
        grafo = new Grafo(dirigido);
        painel.mostrar(grafo);
        saida.setText("");
        imprimir("Novo grafo " + (dirigido ? "dirigido" : "não dirigido") + " criado.");
    }

    private void carregarExemplo(boolean dirigido) {
        grafo = new Grafo(dirigido);
        for (String id : new String[]{"A", "B", "C", "D", "E", "F"}) {
            grafo.inserirVertice(id);
        }
        if (dirigido) {
            grafo.inserirAresta("r1", "A", "B", 3);
            grafo.inserirAresta("r2", "B", "C", 2);
            grafo.inserirAresta("r3", "C", "A", 4);
            grafo.inserirAresta("r4", "C", "D", 7);
            grafo.inserirAresta("r5", "D", "E", 1);
            grafo.inserirAresta("r6", "E", "D", 5);
            grafo.inserirAresta("r7", "E", "F", 6);
        } else {
            grafo.inserirAresta("a1", "A", "B", 4);
            grafo.inserirAresta("a2", "A", "C", 2);
            grafo.inserirAresta("a3", "B", "C", 1);
            grafo.inserirAresta("a4", "B", "D", 5);
            grafo.inserirAresta("a5", "C", "D", 8);
            grafo.inserirAresta("a6", "C", "E", 10);
            grafo.inserirAresta("a7", "D", "E", 2);
            grafo.inserirAresta("a8", "D", "F", 6);
            grafo.inserirAresta("a9", "E", "F", 3);
        }
        painel.mostrar(grafo);
        saida.setText("");
        imprimir(grafo.formatarGrafo());
    }

    /**
     Mapa rodoviário do Paraná usado para testar o A*. Os pesos das arestas
     são a distância por estrada, em quilômetros. As coordenadas geográficas
     ficam nos vértices e alimentam a heurística de Haversine.
     */
    private void carregarMapaParana() {
        grafo = new Grafo(false);

        // Coordenadas geográficas das sedes municipais, conforme o IBGE.
        grafo.inserirVertice("Curitiba", -25.4133, -49.2679);
        grafo.inserirVertice("Paranaguá", -25.5189, -48.5091);
        grafo.inserirVertice("Ponta Grossa", -25.0964, -50.1722);
        grafo.inserirVertice("São Mateus do Sul", -25.8732, -50.3855);
        grafo.inserirVertice("Guarapuava", -25.3863, -51.4699);
        grafo.inserirVertice("Londrina", -23.3355, -51.1506);
        grafo.inserirVertice("Maringá", -23.4240, -51.9395);
        grafo.inserirVertice("Umuarama", -23.7595, -53.3118);
        grafo.inserirVertice("Toledo", -24.7227, -53.7403);
        grafo.inserirVertice("Cascavel", -24.9530, -53.4796);
        grafo.inserirVertice("Foz do Iguaçu", -25.5468, -54.5884);
        grafo.inserirVertice("Francisco Beltrão", -26.0802, -53.0554);

        grafo.inserirAresta("e1", "Umuarama", "Maringá", 190);
        grafo.inserirAresta("e2", "Umuarama", "Toledo", 126);
        grafo.inserirAresta("e3", "Maringá", "Londrina", 114);
        grafo.inserirAresta("e4", "Maringá", "Ponta Grossa", 314);
        grafo.inserirAresta("e5", "Londrina", "Ponta Grossa", 273);
        grafo.inserirAresta("e6", "Toledo", "Cascavel", 50);
        grafo.inserirAresta("e7", "Cascavel", "Foz do Iguaçu", 143);
        grafo.inserirAresta("e8", "Cascavel", "Francisco Beltrão", 186);
        grafo.inserirAresta("e9", "Cascavel", "Guarapuava", 250);
        grafo.inserirAresta("e10", "Guarapuava", "Ponta Grossa", 165);
        grafo.inserirAresta("e11", "Francisco Beltrão", "São Mateus do Sul", 354);
        grafo.inserirAresta("e12", "São Mateus do Sul", "Curitiba", 157);
        grafo.inserirAresta("e13", "Ponta Grossa", "Curitiba", 114);
        grafo.inserirAresta("e14", "Curitiba", "Paranaguá", 90);

        painel.mostrar(grafo);
        saida.setText("");
        imprimir("Mapa do Paraná carregado: 12 cidades e 14 estradas.\n"
                + "Pesos em quilômetros por estrada. Coordenadas geográficas nos vértices.");
        imprimir(grafo.formatarGrafo());
    }

    /**
     Grafo do trabalho do caixeiro viajante: 10 cidades e 21 ligações, com o
     depósito na cidade 1. Os pesos são os custos de deslocamento entre as
     cidades.

     O grafo é esparso: das 45 ligações possíveis entre 10 cidades, só 21
     existem. É por isso que quase toda rota sorteada ao acaso é impossível,
     e é o que torna obrigatório o tratamento de ligação inexistente com
     custo muito alto dentro do algoritmo genético.
     */
    private void carregarCaixeiroViajante() {
        grafo = new Grafo(false);

        for (String id : new String[]{"1", "2", "3", "4", "8", "9", "10", "12", "13", "14"}) {
            grafo.inserirVertice(id);
        }

        grafo.inserirAresta("a1", "1", "2", 20);
        grafo.inserirAresta("a2", "1", "8", 29);
        grafo.inserirAresta("a3", "1", "12", 29);
        grafo.inserirAresta("a4", "1", "13", 37);
        grafo.inserirAresta("a5", "2", "3", 25);
        grafo.inserirAresta("a6", "2", "8", 28);
        grafo.inserirAresta("a7", "2", "12", 39);
        grafo.inserirAresta("a8", "3", "4", 25);
        grafo.inserirAresta("a9", "3", "8", 30);
        grafo.inserirAresta("a10", "3", "13", 54);
        grafo.inserirAresta("a11", "4", "9", 23);
        grafo.inserirAresta("a12", "4", "10", 33);
        grafo.inserirAresta("a13", "4", "14", 56);
        grafo.inserirAresta("a14", "8", "12", 25);
        grafo.inserirAresta("a15", "8", "13", 22);
        grafo.inserirAresta("a16", "9", "10", 26);
        grafo.inserirAresta("a17", "9", "13", 34);
        grafo.inserirAresta("a18", "9", "14", 32);
        grafo.inserirAresta("a19", "10", "14", 30);
        grafo.inserirAresta("a20", "12", "13", 27);
        grafo.inserirAresta("a21", "13", "14", 24);

        painel.mostrar(grafo);
        saida.setText("");
        imprimir("Grafo do caixeiro viajante carregado: 10 cidades e 21 ligações.\n"
                + "Depósito na cidade 1. Use Algoritmos, Caixeiro viajante,"
                + " para rodar o algoritmo genético.");
        imprimir(grafo.formatarGrafo());
    }

    private void carregarDeArquivo() {
        JFileChooser seletor = new JFileChooser(new File("."));
        seletor.setDialogTitle("Carregar grafo de arquivo");

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletor.getSelectedFile();
        try {
            grafo = ArquivoGrafo.carregar(arquivo);
            painel.mostrar(grafo);
            saida.setText("");
            imprimir("Grafo carregado de " + arquivo.getName() + ".");
            imprimir(grafo.formatarGrafo());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro ao carregar o arquivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarEmArquivo() {
        if (grafo.getVertices().isEmpty()) {
            JOptionPane.showMessageDialog(this, "O grafo não possui vértices.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser seletor = new JFileChooser(new File("."));
        seletor.setDialogTitle("Salvar grafo em arquivo");
        seletor.setSelectedFile(new File("grafo.txt"));

        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File arquivo = seletor.getSelectedFile();
        try {
            ArquivoGrafo.salvar(grafo, arquivo);
            imprimir("Grafo gravado em " + arquivo.getName() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Erro ao gravar o arquivo", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    // OPERAÇÕES
    // ============================================================

    private void inserirVertice() {
        String id = perguntar("Identificador do novo vértice:");
        if (id == null) {
            return;
        }
        try {
            grafo.inserirVertice(id);
            imprimir("Vértice inserido: " + id);
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void inserirAresta() {
        String id = perguntar("Identificador da aresta/arco:");
        if (id == null) {
            return;
        }
        String origem = perguntar(grafo.isDirigido() ? "Vértice de origem:" : "Primeiro vértice:");
        if (origem == null) {
            return;
        }
        String destino = perguntar(grafo.isDirigido() ? "Vértice de destino:" : "Segundo vértice:");
        if (destino == null) {
            return;
        }
        String texto = perguntar("Peso (custo):");
        if (texto == null) {
            return;
        }
        try {
            grafo.inserirAresta(id, origem, destino, Double.parseDouble(texto.replace(',', '.')));
            imprimir("Ligação inserida: " + grafo.buscarAresta(id));
        } catch (NumberFormatException ex) {
            erro(new IllegalArgumentException("Peso inválido: " + texto));
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void removerVertice() {
        String id = perguntar("Vértice a remover:");
        if (id == null) {
            return;
        }
        try {
            grafo.removerVertice(id);
            imprimir("Vértice removido: " + id + "\n" + grafo.formatarGrafo());
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void removerAresta() {
        String id = perguntar("Aresta/arco a remover:");
        if (id == null) {
            return;
        }
        try {
            grafo.removerAresta(id);
            imprimir("Ligação removida: " + id + "\n" + grafo.formatarGrafo());
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void adjacencia() {
        String v = perguntar("Primeiro vértice (v):");
        if (v == null) {
            return;
        }
        String w = perguntar("Segundo vértice (w):");
        if (w == null) {
            return;
        }
        imprimir(v + " e " + w + " são adjacentes? " + (grafo.saoAdjacentes(v, w) ? "SIM" : "NÃO"));
    }

    private void peso() {
        String id = perguntar("Identificador da aresta/arco:");
        if (id == null) {
            return;
        }
        try {
            imprimir("Peso de " + id + ": " + Aresta.formatarPeso(grafo.retornarValorAresta(id)));
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void extremidades() {
        String id = perguntar("Identificador da aresta/arco:");
        if (id == null) {
            return;
        }
        try {
            imprimir(grafo.formatarExtremidades(id));
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    // ============================================================
    // ALGORITMOS
    // ============================================================

    private void prim() {
        try {
            // Não há vértice a escolher: a árvore geradora mínima é propriedade
            // do grafo e o custo total não depende de onde a construção começa.
            Grafo.ResultadoAGM agm = grafo.prim();

            String texto = "===== PRIM: ÁRVORE GERADORA MÍNIMA =====\n";
            for (Aresta a : agm.getArestas()) {
                texto += "  " + a.getId() + ": " + a.getOrigem().getId()
                        + " -- " + a.getDestino().getId()
                        + "  peso " + a.getPesoFormatado() + "\n";
            }
            texto += "Arestas: " + agm.getArestas().size()
                    + "   CUSTO TOTAL: " + Aresta.formatarPeso(agm.getCusto());
            if (agm.isFloresta()) {
                texto += "\nGrafo desconexo: floresta com " + agm.getComponentes() + " árvores.";
            }
            imprimir(texto);

            painel.realcar(agm.getArestas(), idsDe(agm.getArestas()), null);
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void busca() {
        String origem = perguntar("Vértice de saída:");
        if (origem == null) {
            return;
        }
        String destino = perguntar("Vértice de chegada:");
        if (destino == null) {
            return;
        }
        try {
            Grafo.ResultadoBusca b = grafo.buscaEmProfundidade(origem, destino);

            String texto = "===== BUSCA EM PROFUNDIDADE GUIADA =====\n";
            texto += "Saída: " + b.getOrigem().getId()
                    + "   Chegada: " + b.getDestino().getId() + "\n";
            texto += "Ordem de visita: " + b.getOrdemVisita() + "\n";
            texto += "Arestas da árvore:\n";
            for (Aresta a : b.getArestasArvore()) {
                texto += "  " + a.getId() + ": " + a.getOrigem().getId()
                        + (grafo.isDirigido() ? " -> " : " -- ") + a.getDestino().getId()
                        + "  peso " + a.getPesoFormatado() + "\n";
            }
            if (b.isEncontrou()) {
                texto += "Caminho: " + b.getCaminhoVertices()
                        + "   custo " + Aresta.formatarPeso(b.getCustoCaminho());
            } else {
                texto += b.getDestino().getId() + " não é alcançável a partir de "
                        + b.getOrigem().getId() + ".";
            }
            imprimir(texto);

            Map<String, Color> cores = new HashMap<>();
            cores.put(b.getOrigem().getId(), new Color(0xA8, 0xE0, 0xB0));
            cores.put(b.getDestino().getId(), new Color(0xF5, 0xB4, 0xA8));
            painel.realcar(b.getArestasArvore(), idsDe(b.getCaminhoArestas()), cores);
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void dsatur() {
        try {
            Grafo.ResultadoColoracao r = grafo.dsatur();

            String texto = "===== DSATUR: COLORAÇÃO DO GRAFO =====\n";
            texto += "Cores utilizadas: " + r.getTotalCores() + "\n\n";

            for (Vertice v : grafo.getVertices()) {
                texto += String.format("  %-20s cor %d%n", v.getId(), r.getCores().get(v));
            }

            texto += "\nColoração própria, nenhuma aresta com as duas pontas da mesma cor: "
                    + (grafo.coloracaoValida(r.getCores()) ? "SIM" : "NÃO");
            imprimir(texto);

            Map<String, Color> cores = new HashMap<>();
            for (Map.Entry<Vertice, Integer> e : r.getCores().entrySet()) {
                cores.put(e.getKey().getId(), PainelGrafo.corDaClasse(e.getValue()));
            }
            painel.realcar(null, null, cores);
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void aEstrela() {
        String origem = perguntar("Cidade de origem:");
        if (origem == null) {
            return;
        }
        String destino = perguntar("Cidade de destino:");
        if (destino == null) {
            return;
        }
        try {
            Grafo.ResultadoCaminho r = grafo.aEstrela(origem, destino);

            String texto = "===== A*: CAMINHO MÍNIMO =====\n";
            texto += "Origem: " + r.getOrigem().getId()
                    + "   Destino: " + r.getDestino().getId() + "\n\n";

            // O enunciado exige a tabela h(n) na tela, montada em relação ao
            // destino escolhido e calculada pela fórmula de Haversine.
            texto += "h(n) em linha reta até " + r.getDestino().getId()
                    + ", pela fórmula de Haversine:\n";
            for (Map.Entry<Vertice, Double> e : grafo.heuristicas(destino).entrySet()) {
                texto += String.format("  %-20s %8.1f km%n", e.getKey().getId(), e.getValue());
            }

            texto += "\nOrdem de expansão: " + r.getOrdemExpansao() + "\n";

            if (r.isEncontrou()) {
                texto += "CAMINHO: " + r.getCaminhoVertices() + "\n";
                texto += "Arestas percorridas:\n";
                for (Aresta a : r.getCaminhoArestas()) {
                    texto += "  " + a.getId() + ": " + a.getOrigem().getId()
                            + (grafo.isDirigido() ? " -> " : " -- ") + a.getDestino().getId()
                            + "  " + a.getPesoFormatado() + " km\n";
                }
                texto += "CUSTO TOTAL: " + Aresta.formatarPeso(r.getCustoTotal()) + " km";
            } else {
                texto += r.getDestino().getId() + " não é alcançável a partir de "
                        + r.getOrigem().getId() + ".";
            }
            imprimir(texto);

            Map<String, Color> cores = new HashMap<>();
            cores.put(r.getOrigem().getId(), new Color(0xA8, 0xE0, 0xB0));
            cores.put(r.getDestino().getId(), new Color(0xF5, 0xB4, 0xA8));
            painel.realcar(null, idsDe(r.getCaminhoArestas()), cores);
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private void roy() {
        List<List<Vertice>> componentes = grafo.royComponentes();

        String texto = "===== ROY: COMPONENTES "
                + (grafo.isDirigido() ? "FORTEMENTE CONEXAS" : "CONEXAS") + " =====\n";

        Map<String, Color> cores = new HashMap<>();
        for (int i = 0; i < componentes.size(); i++) {
            texto += "C" + (i + 1) + " = " + componentes.get(i) + "\n";
            for (Vertice v : componentes.get(i)) {
                cores.put(v.getId(), PainelGrafo.PALETA[i % PainelGrafo.PALETA.length]);
            }
        }
        texto += "Total de componentes: " + componentes.size();
        imprimir(texto);

        painel.realcar(null, null, cores);
    }

    // ============================================================
    // CAIXEIRO VIAJANTE
    // ============================================================

    /** Estado inicial da pergunta feita no começo de cada geração. */
    private static final int PERGUNTAR = 0;

    /** O usuário pediu para não ser mais questionado nesta execução. */
    private static final int NAO_PERGUNTAR_MAIS = -1;

    /**
     Pede os parâmetros do algoritmo genético em um único formulário e
     dispara a busca. Os limites de cada parâmetro são os definidos pelo
     trabalho e são conferidos antes de a busca começar.
     */
    private void caixeiroViajante() {
        if (grafo.getVertices().size() < 3) {
            erro(new IllegalArgumentException(
                    "O caixeiro viajante precisa de pelo menos 3 cidades no grafo."));
            return;
        }

        JTextField campoDeposito = new JTextField(grafo.getVertices().get(0).getId());
        JTextField campoPopulacao = new JTextField("300");
        JTextField campoIntervalo = new JTextField("80");
        JTextField campoCruzamento = new JTextField("70");
        JTextField campoMutacao = new JTextField("1");
        JTextField campoGeracoes = new JTextField("50");

        JPanel formulario = new JPanel(new GridLayout(0, 2, 6, 4));
        formulario.add(new JLabel("Cidade do depósito (saída e chegada):"));
        formulario.add(campoDeposito);
        formulario.add(new JLabel("Tamanho da população (mínimo 100):"));
        formulario.add(campoPopulacao);
        formulario.add(new JLabel("Intervalo de geração, % substituída:"));
        formulario.add(campoIntervalo);
        formulario.add(new JLabel("Taxa de cruzamento, % (60 a 80):"));
        formulario.add(campoCruzamento);
        formulario.add(new JLabel("Taxa de mutação, % (0,5 a 1):"));
        formulario.add(campoMutacao);
        formulario.add(new JLabel("Máximo de gerações (mínimo 50):"));
        formulario.add(campoGeracoes);

        int opcao = JOptionPane.showConfirmDialog(this, formulario,
                "Caixeiro viajante: parâmetros do algoritmo genético",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcao != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            AlgoritmoGenetico.Parametros parametros = new AlgoritmoGenetico.Parametros();
            parametros.tamanhoPopulacao = Integer.parseInt(campoPopulacao.getText().trim());
            parametros.intervaloGeracao = Integer.parseInt(campoIntervalo.getText().trim());
            parametros.taxaCruzamento = lerDecimal(campoCruzamento.getText());
            parametros.taxaMutacao = lerDecimal(campoMutacao.getText());
            parametros.maxGeracoes = Integer.parseInt(campoGeracoes.getText().trim());

            String idDeposito = campoDeposito.getText().trim();
            Vertice deposito = grafo.buscarVertice(idDeposito);
            if (deposito == null) {
                throw new IllegalArgumentException("O depósito não existe no grafo: " + idDeposito);
            }

            executarAlgoritmoGenetico(
                    new AlgoritmoGenetico(grafo, deposito, parametros), parametros);
        } catch (NumberFormatException ex) {
            erro(new IllegalArgumentException("Informe apenas números nos parâmetros."));
        } catch (RuntimeException ex) {
            erro(ex);
        }
    }

    private double lerDecimal(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    /**
     Roda a busca geração a geração.

     Antes de cada geração o usuário é questionado se quer ver os indivíduos
     e seus custos, como pede o trabalho.

     A busca termina por convergência, quando 80 por cento da população
     repete a mesma rota, ou ao atingir o número máximo de gerações, caso em
     que o usuário pode pedir mais 20.
     */
    private void executarAlgoritmoGenetico(AlgoritmoGenetico ag,
                                           AlgoritmoGenetico.Parametros parametros) {
        ag.inicializar();

        String texto = "===== CAIXEIRO VIAJANTE: ALGORITMO GENÉTICO =====\n";
        texto += "Depósito: " + ag.getDeposito().getId()
                + "      Cidades no grafo: " + grafo.getVertices().size() + "\n";
        texto += "População: " + parametros.tamanhoPopulacao
                + "      Intervalo de geração: " + parametros.intervaloGeracao + "%"
                + " (" + ag.quantidadeMantida() + " melhores mantidos por elitismo)\n";
        texto += "Seleção: torneio      Cruzamento: PMX de 2 pontos, "
                + Aresta.formatarPeso(parametros.taxaCruzamento) + "%"
                + "      Mutação: troca, " + Aresta.formatarPeso(parametros.taxaMutacao) + "%\n";
        texto += "Máximo de gerações: " + parametros.maxGeracoes
                + "      Custo de ligação inexistente: "
                + Aresta.formatarPeso(ag.getPenalidade()) + "\n";
        texto += "População inicial sorteada: " + ag.quantidadeViaveis()
                + " rotas possíveis em " + parametros.tamanhoPopulacao + " indivíduos.";
        imprimir(texto);

        int limite = parametros.maxGeracoes;
        int pergunta = PERGUNTAR;
        boolean convergiu = false;

        while (true) {
            pergunta = perguntarPopulacao(ag, pergunta);
            ag.novaGeracao();

            if (ag.convergiu()) {
                convergiu = true;
                break;
            }

            if (ag.getGeracao() >= limite) {
                int opcao = JOptionPane.showConfirmDialog(this,
                        "Limite de " + limite + " gerações atingido.\n"
                                + "Melhor custo até aqui: "
                                + Aresta.formatarPeso(ag.getMelhor().getCusto())
                                + "\n\nContinuar por mais 20 gerações?",
                        "Caixeiro viajante", JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);

                if (opcao != JOptionPane.YES_OPTION) {
                    break;
                }
                limite += 20;
            }
        }

        mostrarMelhorRota(ag, convergiu);
    }

    /**
     Questiona o usuário, no início da geração, se ele quer ver os indivíduos
     e seus custos. Mostra os 10 ou os 20 melhores, como o trabalho permite.

     A opção de parar de perguntar existe porque a busca costuma passar de 50
     gerações, e um diálogo por geração tornaria o programa inutilizável.
     Fechar o diálogo tem o mesmo efeito.
     */
    private int perguntarPopulacao(AlgoritmoGenetico ag, int estado) {
        if (estado == NAO_PERGUNTAR_MAIS) {
            return estado;
        }

        String[] opcoes = {"Ver 10 melhores", "Ver 20 melhores",
                "Não ver", "Parar de perguntar"};

        int escolha = JOptionPane.showOptionDialog(this,
                "Geração " + ag.getGeracao() + ", melhor custo "
                        + Aresta.formatarPeso(ag.getMelhor().getCusto())
                        + ".\nMostrar os indivíduos da população e seus custos?",
                "Caixeiro viajante", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);

        if (escolha == 0 || escolha == 1) {
            imprimir(resumoDaGeracao(ag) + "\n" + ag.formatarMelhores(escolha == 0 ? 10 : 20));
            return PERGUNTAR;
        }
        return (escolha == 2) ? PERGUNTAR : NAO_PERGUNTAR_MAIS;
    }

    private String resumoDaGeracao(AlgoritmoGenetico ag) {
        return "----- Geração " + ag.getGeracao()
                + "   melhor custo " + Aresta.formatarPeso(ag.getMelhor().getCusto())
                + "   rotas possíveis: " + ag.quantidadeViaveis()
                + "/" + ag.getPopulacao().size()
                + "   população igual à melhor: " + Math.round(ag.percentualIguais()) + "%";
    }

    /**
     Resultado final: a melhor rota encontrada, seu custo, os trechos
     percorridos e o desenho com a rota destacada sobre o grafo. O custo
     também vai para a legenda do desenho, como pede o trabalho.
     */
    private void mostrarMelhorRota(AlgoritmoGenetico ag, boolean convergiu) {
        Individuo melhor = ag.getMelhor();
        Vertice deposito = ag.getDeposito();

        String texto = "===== RESULTADO DO ALGORITMO GENÉTICO =====\n";
        texto += "Gerações executadas: " + ag.getGeracao() + "\n";
        texto += "Parada por: " + (convergiu
                ? "convergência, " + Math.round(ag.percentualIguais())
                        + "% da população com a mesma rota"
                : "número máximo de gerações") + "\n\n";

        texto += "MELHOR ROTA: " + melhor.formatarRota(deposito) + "\n";
        texto += "CUSTO TOTAL: " + Aresta.formatarPeso(melhor.getCusto()) + "\n\n";

        texto += "Trechos percorridos:\n";
        List<Vertice> completa = melhor.rotaCompleta(deposito);
        for (int i = 0; i < completa.size() - 1; i++) {
            Aresta ligacao = grafo.arestaEntre(completa.get(i), completa.get(i + 1));
            texto += "  " + completa.get(i).getId() + " -> " + completa.get(i + 1).getId()
                    + "   " + (ligacao == null
                            ? "LIGAÇÃO INEXISTENTE, custo "
                                    + Aresta.formatarPeso(ag.getPenalidade())
                            : ligacao.getId() + ", peso " + ligacao.getPesoFormatado()) + "\n";
        }

        if (!melhor.isViavel()) {
            texto += "\nATENÇÃO: a melhor rota encontrada ainda usa "
                    + melhor.getLigacoesInexistentes()
                    + " ligações que não existem no grafo. Execute novamente ou"
                    + " aumente o número de gerações.";
        }
        imprimir(texto);

        // Só as ligações da rota são desenhadas, e o depósito recebe cor
        // própria. Com as 21 ligações do grafo na tela o ciclo ficaria
        // ilegível, e o que o trabalho pede é mostrar a rota.
        Map<String, Color> cores = new HashMap<>();
        cores.put(deposito.getId(), new Color(0xF5, 0xB4, 0xA8));

        List<Aresta> arestasDaRota = melhor.arestasDaRota(grafo, deposito);
        painel.realcar(arestasDaRota, idsDe(arestasDaRota), cores);
        painel.setLegenda("Melhor rota: " + melhor.formatarRota(deposito)
                + "      custo " + Aresta.formatarPeso(melhor.getCusto()));
    }

    // ============================================================
    // APOIO
    // ============================================================

    private Set<String> idsDe(List<Aresta> arestas) {
        Set<String> ids = new HashSet<>();
        for (Aresta a : arestas) {
            ids.add(a.getId());
        }
        return ids;
    }

    private String perguntar(String mensagem) {
        String texto = JOptionPane.showInputDialog(this, mensagem);
        return (texto == null || texto.trim().isEmpty()) ? null : texto.trim();
    }

    private void imprimir(String texto) {
        saida.append(texto + "\n\n");
        saida.setCaretPosition(saida.getDocument().getLength());
        status.setText("Tipo: " + (grafo.isDirigido() ? "dirigido" : "não dirigido")
                + "     Vértices: " + grafo.getVertices().size()
                + "     Ligações: " + grafo.getArestas().size()
                + "     Representação: lista de adjacência");
        painel.repaint();
    }

    private void erro(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
