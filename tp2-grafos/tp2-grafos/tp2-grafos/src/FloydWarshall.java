import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Caminho mínimo entre TODOS OS PARES de vértices pelo algoritmo de Floyd-Warshall,
 * como no Cormen (FLOYD-WARSHALL), com a matriz de predecessores PI:
 *
 *   D(0) = W        (W[i][j] = 0 se i = j, w(i, j) se há aresta, infinito se não há)
 *   para k = 1 .. n:
 *       para i = 1 .. n:
 *           para j = 1 .. n:
 *               se d[i][k] + d[k][j] < d[i][j]:
 *                   d[i][j] = d[i][k] + d[k][j];  pi[i][j] = pi[k][j]
 *
 * O algoritmo trabalha sobre uma MATRIZ (a W do Cormen), qualquer que seja a representação
 * do grafo: a W é montada percorrendo adj(u) de cada vértice, e depois os três laços
 * custam Theta(V³). Por isso o tempo quase não muda entre LA e MA.
 *
 * Aceita pesos negativos. Se existir ciclo de peso negativo, algum d[i][i] fica negativo,
 * e o algoritmo avisa que as distâncias não valem.
 * Arestas paralelas não existem (grafo simples); laços (u, u) com peso positivo são ignorados,
 * porque d[u][u] = 0 já é melhor.
 */
public class FloydWarshall {

    private final IGraph grafo;
    private final double[][] dist;
    private final int[][] pred;
    private boolean cicloNegativo;

    public FloydWarshall(IGraph grafo) {
        this.grafo = grafo;
        int n = grafo.numVertices();
        dist = new double[n][n];
        pred = new int[n][n];
        executar();
    }

    private void executar() {
        int n = grafo.numVertices();
        // D(0) = W e PI(0)
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.POSITIVE_INFINITY);
            Arrays.fill(pred[i], -1);
            dist[i][i] = 0;
        }
        for (int u = 0; u < n; u++) {
            for (Edge e : grafo.adj(u)) {
                int v = GraphUtils.outroExtremo(e, u);
                if (e.getWeight() < dist[u][v]) {
                    dist[u][v] = e.getWeight();
                    pred[u][v] = u;
                }
            }
        }
        // os três laços do Cormen
        for (int k = 0; k < n; k++) {
            double[] dk = dist[k];
            int[] pk = pred[k];
            for (int i = 0; i < n; i++) {
                double dik = dist[i][k];
                if (dik == Double.POSITIVE_INFINITY) {
                    continue; // nenhum caminho i -> k: a linha i não muda nesta iteração
                }
                double[] di = dist[i];
                int[] pi = pred[i];
                for (int j = 0; j < n; j++) {
                    double novo = dik + dk[j];
                    if (novo < di[j]) {
                        di[j] = novo;
                        pi[j] = pk[j];
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                cicloNegativo = true;
                break;
            }
        }
    }

    public double[][] getDist() {
        return dist;
    }

    public int[][] getPred() {
        return pred;
    }

    public boolean temCicloNegativo() {
        return cicloNegativo;
    }

    /** Caminho mínimo de i até j (PRINT-ALL-PAIRS-SHORTEST-PATH), ou lista vazia se não existe. */
    public List<Integer> caminho(int i, int j) {
        List<Integer> c = new ArrayList<>();
        if (dist[i][j] == Double.POSITIVE_INFINITY || cicloNegativo) {
            return c;
        }
        int x = j;
        for (int passos = 0; x != i && passos <= dist.length; passos++) {
            c.add(0, x);
            x = pred[i][x];
            if (x == -1) {
                return new ArrayList<>();
            }
        }
        c.add(0, i);
        return c;
    }

    /** Quantos pares (i, j), com i diferente de j, têm caminho. */
    public long paresAlcancaveis() {
        long c = 0;
        for (int i = 0; i < dist.length; i++) {
            for (int j = 0; j < dist.length; j++) {
                if (i != j && dist[i][j] != Double.POSITIVE_INFINITY) {
                    c++;
                }
            }
        }
        return c;
    }

    /** Maior distância finita entre dois vértices (o "diâmetro ponderado"). */
    public double maiorDistancia() {
        double max = 0;
        for (double[] linha : dist) {
            for (double d : linha) {
                if (d != Double.POSITIVE_INFINITY && d > max) {
                    max = d;
                }
            }
        }
        return max;
    }

    private String rotulo(int v) {
        return grafo.vertices().get(v).getLabel();
    }

    /** Matriz D final e, para um vértice de origem, os caminhos até os demais. */
    public String relatorio(int origemCaminhos) {
        int n = dist.length;
        StringBuilder sb = new StringBuilder("Floyd-Warshall | matriz D de distancias minimas (linha = origem)\n");
        if (cicloNegativo) {
            sb.append("ATENCAO: ha ciclo de peso negativo (algum d[i][i] < 0); as distancias nao valem.\n");
        }
        sb.append("      ");
        for (int j = 0; j < n; j++) {
            sb.append(String.format("%6s", rotulo(j)));
        }
        sb.append('\n');
        for (int i = 0; i < n; i++) {
            sb.append(String.format("%5s:", rotulo(i)));
            for (int j = 0; j < n; j++) {
                sb.append(String.format("%6s", dist[i][j] == Double.POSITIVE_INFINITY ? "inf"
                        : GraphUtils.formatarPeso(dist[i][j])));
            }
            sb.append('\n');
        }
        if (!cicloNegativo) {
            sb.append("Caminhos a partir de ").append(rotulo(origemCaminhos)).append(":\n");
            for (int j = 0; j < n; j++) {
                List<Integer> c = caminho(origemCaminhos, j);
                StringBuilder s = new StringBuilder();
                for (int x : c) {
                    s.append(s.length() == 0 ? "" : " -> ").append(rotulo(x));
                }
                sb.append(String.format("  ate %s: %s%n", rotulo(j), c.isEmpty() ? "(nao alcancavel)" : s));
            }
        }
        return sb.toString();
    }

    public String relatorio() {
        return relatorio(0);
    }
}
