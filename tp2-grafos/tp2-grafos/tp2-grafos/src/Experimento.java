import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Function;

/**
 * Experimento do TP2: tempo de execução de Bellman-Ford e Dijkstra com o grafo representado
 * por lista de adjacência (LA) e por matriz de adjacência (MA), nos 15 grafos do professor.
 *
 * Fator A: representação (LA, MA). Fator B: tipo de grafo (densidade nominal 0,2 a 1,0).
 * Variável de resposta: tempo de execução do algoritmo (System.nanoTime), sem a leitura do arquivo.
 *
 * Procedimento, para cada arquivo:
 *   1. lê o grafo em LA e em MA (fora da medição) e confere que Bellman-Ford e Dijkstra,
 *      nas duas representações, dão exatamente as mesmas distâncias;
 *   2. mede a memória ocupada por cada representação (mediana de 5 construções);
 *   0. (uma vez) aquecimento global da JVM, ver aquecimentoGlobal;
 *   3. aquecimento: roda cada combinação (representação x algoritmo) AQUEC vezes sem medir;
 *   4. faz REPS rodadas; em cada uma, as 4 combinações rodam uma vez, em ORDEM SORTEADA,
 *      para que efeitos de tempo (aquecimento, coletor de lixo, outros processos) não
 *      favoreçam sempre a mesma combinação.
 *
 * Saídas (CSV, um valor por linha):
 *   resultados/tempos.csv   arquivo,V,E_nominal,E_real,dens_nominal,dens_real,repr,algoritmo,rodada,tempo_ns
 *   resultados/memoria.csv  arquivo,V,E_nominal,E_real,dens_nominal,dens_real,repr,bytes
 *
 * Uso: java -cp bin Experimento [--reps 30] [--aquec 5] [--pasta grafos] [--saida resultados] [--seed 2026]
 */
public final class Experimento {

    public static final int REPS_PADRAO = 30;
    public static final int AQUEC_PADRAO = 5;
    public static final String SAIDA_PADRAO = "resultados";
    private static final int ORIGEM = 0;

    private Experimento() {
    }

    private record Combinacao(String repr, String algoritmo, IGraph grafo, Function<IGraph, CaminhoMinimo> rodar) {
    }

    public static void main(String[] args) throws IOException {
        int reps = REPS_PADRAO;
        int aquec = AQUEC_PADRAO;
        String pasta = "grafos";
        String saida = SAIDA_PADRAO;
        long seed = 2026L;
        for (int i = 0; i + 1 < args.length; i += 2) {
            switch (args[i]) {
                case "--reps" -> reps = Integer.parseInt(args[i + 1]);
                case "--aquec" -> aquec = Integer.parseInt(args[i + 1]);
                case "--pasta" -> pasta = args[i + 1];
                case "--saida" -> saida = args[i + 1];
                case "--seed" -> seed = Long.parseLong(args[i + 1]);
                default -> throw new IllegalArgumentException("opcao desconhecida: " + args[i]);
            }
        }
        if (reps < 10) {
            throw new IllegalArgumentException("o enunciado pede pelo menos 10 execucoes por configuracao");
        }
        executar(pasta, reps, aquec, saida, seed);
    }

    public static void executar(String pasta, int reps, int aquec, String saida, long seed) throws IOException {
        File[] arquivos = new File(pasta).listFiles((d, nome) -> nome.matches("sample\\d+-\\d+\\.gr"));
        if (arquivos == null || arquivos.length == 0) {
            throw new IOException("nenhum arquivo sampleV-E.gr na pasta " + pasta);
        }
        Arrays.sort(arquivos, (a, b) -> {
            int[] x = vertArestas(a.getName());
            int[] y = vertArestas(b.getName());
            return x[0] != y[0] ? Integer.compare(x[0], y[0]) : Integer.compare(x[1], y[1]);
        });
        Path dir = Path.of(saida);
        Files.createDirectories(dir);
        Random sorteio = new Random(seed);
        long inicioTotal = System.nanoTime();

        System.out.printf("Experimento: %d arquivos, %d rodadas, %d aquecimentos, origem = vertice %d%n",
                arquivos.length, reps, aquec, ORIGEM);
        System.out.printf("Java %s | %s %s | %d nucleos | heap max %d MB%n",
                System.getProperty("java.version"), System.getProperty("os.name"), System.getProperty("os.arch"),
                Runtime.getRuntime().availableProcessors(), Runtime.getRuntime().maxMemory() >> 20);

        aquecimentoGlobal(arquivos);

        try (PrintWriter tempos = new PrintWriter(Files.newBufferedWriter(dir.resolve("tempos.csv")));
             PrintWriter memoria = new PrintWriter(Files.newBufferedWriter(dir.resolve("memoria.csv")))) {
            tempos.println("arquivo,V,E_nominal,E_real,dens_nominal,dens_real,repr,algoritmo,rodada,tempo_ns");
            memoria.println("arquivo,V,E_nominal,E_real,dens_nominal,dens_real,repr,bytes");

            for (File arq : arquivos) {
                String caminho = arq.getPath();
                int[] ve = vertArestas(arq.getName());
                IGraph la = GraphReader.ler(caminho, GraphReader.Representacao.LA).grafo();
                IGraph ma = GraphReader.ler(caminho, GraphReader.Representacao.MA).grafo();
                int v = la.numVertices();
                double densNominal = (double) ve[1] / ((double) v * (v - 1));
                String prefixo = String.format(Locale.ROOT, "%s,%d,%d,%d,%.1f,%.4f", arq.getName(), v, ve[1],
                        la.numEdges(), densNominal, GraphUtils.densidade(la));

                conferir(arq.getName(), la, ma);

                long memLa = memoriaMediana(() -> lerSemErro(caminho, GraphReader.Representacao.LA));
                long memMa = memoriaMediana(() -> lerSemErro(caminho, GraphReader.Representacao.MA));
                memoria.println(prefixo + ",LA," + memLa);
                memoria.println(prefixo + ",MA," + memMa);

                List<Combinacao> combs = new ArrayList<>(List.of(
                        new Combinacao("LA", "Bellman-Ford", la, g -> new BellmanFord(g, ORIGEM)),
                        new Combinacao("LA", "Dijkstra", la, g -> new Dijkstra(g, ORIGEM)),
                        new Combinacao("MA", "Bellman-Ford", ma, g -> new BellmanFord(g, ORIGEM)),
                        new Combinacao("MA", "Dijkstra", ma, g -> new Dijkstra(g, ORIGEM))));

                for (Combinacao c : combs) {
                    for (int i = 0; i < aquec; i++) {
                        c.rodar().apply(c.grafo());
                    }
                }
                for (int r = 1; r <= reps; r++) {
                    Collections.shuffle(combs, sorteio);
                    for (Combinacao c : combs) {
                        long t0 = System.nanoTime();
                        c.rodar().apply(c.grafo());
                        long ns = System.nanoTime() - t0;
                        tempos.println(prefixo + "," + c.repr() + "," + c.algoritmo() + "," + r + "," + ns);
                    }
                }
                tempos.flush();
                memoria.flush();
                System.out.printf("  %-20s |V| = %3d  |E| = %6d  D = %.3f  memoria LA = %6d KB, MA = %6d KB%n",
                        arq.getName(), v, la.numEdges(), GraphUtils.densidade(la), memLa >> 10, memMa >> 10);
            }
        }
        System.out.printf("Concluido em %.1f s. Resultados em %s/tempos.csv e %s/memoria.csv%n",
                (System.nanoTime() - inicioTotal) / 1e9, saida, saida);
    }

    /**
     * Antes de medir qualquer arquivo, roda os dois algoritmos nas duas representações por
     * cerca de 3 segundos num grafo médio (o 2º menor de |V| = 200), para o JIT da JVM já
     * ter compilado o código quando o primeiro arquivo for medido. Sem isso, o primeiro
     * arquivo (|V| = 100, D = 0,2) saía com tempos muito mais dispersos que os demais.
     */
    private static void aquecimentoGlobal(File[] arquivos) throws IOException {
        File escolhido = arquivos[Math.min(arquivos.length - 1, 6)];
        IGraph la = GraphReader.ler(escolhido.getPath(), GraphReader.Representacao.LA).grafo();
        IGraph ma = GraphReader.ler(escolhido.getPath(), GraphReader.Representacao.MA).grafo();
        long fim = System.nanoTime() + 3_000_000_000L;
        int voltas = 0;
        while (System.nanoTime() < fim) {
            new BellmanFord(la, ORIGEM);
            new Dijkstra(la, ORIGEM);
            new BellmanFord(ma, ORIGEM);
            new Dijkstra(ma, ORIGEM);
            voltas++;
        }
        System.out.printf("Aquecimento global: %d voltas em %s%n", voltas, escolhido.getName());
    }

    /** As quatro combinações têm de encontrar exatamente as mesmas distâncias. */
    private static void conferir(String nome, IGraph la, IGraph ma) {
        double[] ref = new BellmanFord(la, ORIGEM).getDist();
        double[][] outros = {
            new Dijkstra(la, ORIGEM).getDist(),
            new BellmanFord(ma, ORIGEM).getDist(),
            new Dijkstra(ma, ORIGEM).getDist()
        };
        for (double[] d : outros) {
            if (!Arrays.equals(ref, d)) {
                throw new IllegalStateException(nome + ": distancias diferentes entre algoritmos/representacoes");
            }
        }
    }

    /** "sample200-15920.gr" -> {200, 15920} */
    private static int[] vertArestas(String nome) {
        String[] p = nome.replace("sample", "").replace(".gr", "").split("-");
        return new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1])};
    }

    private static IGraph lerSemErro(String caminho, GraphReader.Representacao rep) {
        try {
            return GraphReader.ler(caminho, rep).grafo();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Memória ocupada pelo grafo: diferença de heap usado antes e depois de construí-lo,
     * com coleta de lixo antes de cada leitura. Mediana de 5 construções.
     * É uma estimativa (inclui os objetos Vertex e Edge, que as duas representações têm).
     */
    private static long memoriaMediana(java.util.function.Supplier<IGraph> construir) {
        long[] med = new long[5];
        for (int i = 0; i < med.length; i++) {
            long antes = usado();
            IGraph g = construir.get();
            long depois = usado();
            med[i] = depois - antes;
            if (g.numVertices() < 0) {
                System.out.print(""); // mantém g vivo até a segunda medição
            }
        }
        Arrays.sort(med);
        return med[med.length / 2];
    }

    private static long usado() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 3; i++) {
            System.gc();
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return rt.totalMemory() - rt.freeMemory();
    }
}
