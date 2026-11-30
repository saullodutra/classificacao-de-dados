import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fluxo máximo em redes pelo método de Ford-Fulkerson, como no Cormen (FORD-FULKERSON):
 *
 *   f(u, v) = 0 para toda aresta
 *   enquanto existir um caminho aumentante p de s até t na rede residual G_f:
 *       c_f(p) = min{ c_f(u, v) : (u, v) em p }
 *       para cada aresta (u, v) de p:
 *           se (u, v) é aresta de G: f(u, v) = f(u, v) + c_f(p)
 *           senão:                    f(v, u) = f(v, u) - c_f(p)
 *
 * O caminho aumentante é procurado por BUSCA EM LARGURA, o que dá a variante de
 * Edmonds-Karp, O(V · E²), e garante que o método termina mesmo com capacidades reais.
 *
 * A capacidade de cada aresta é o seu peso. O grafo precisa ser dirigido, com capacidades
 * não negativas. Arestas antiparalelas (u -> v e v -> u) são permitidas: a capacidade
 * residual é c_f(u, v) = c(u, v) - f(u, v) + f(v, u), e ao aumentar o fluxo em (u, v)
 * primeiro se cancela o fluxo que houver em (v, u). Laços (u, u) não levam fluxo.
 *
 * As capacidades e os fluxos ficam em matrizes V x V (a rede residual), qualquer que seja a
 * representação do grafo. A BFS da rede residual olha os vizinhos de saída, por adj(u), e os
 * de entrada, por uma lista montada uma vez no início.
 */
public class FordFulkerson {

    private final IGraph grafo;
    private final int fonte;
    private final int sumidouro;
    private final double[][] cap;
    private final double[][] fluxo;
    private final List<List<Integer>> vizinhosResidual;
    private double fluxoMaximo;
    private int caminhosAumentantes;
    private boolean[] ladoFonte; // corte mínimo (S, T): S = alcançáveis a partir de s em G_f

    public FordFulkerson(IGraph grafo, int fonte, int sumidouro) {
        if (grafo.type() != GraphType.DIRECTED) {
            throw new IllegalArgumentException("Ford-Fulkerson precisa de grafo dirigido (rede de fluxo)");
        }
        int n = grafo.numVertices();
        if (fonte < 0 || fonte >= n || sumidouro < 0 || sumidouro >= n) {
            throw new IndexOutOfBoundsException("fonte ou sumidouro fora do intervalo");
        }
        if (fonte == sumidouro) {
            throw new IllegalArgumentException("a fonte e o sumidouro precisam ser vertices diferentes");
        }
        this.grafo = grafo;
        this.fonte = fonte;
        this.sumidouro = sumidouro;
        cap = new double[n][n];
        fluxo = new double[n][n];
        vizinhosResidual = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            vizinhosResidual.add(new ArrayList<>());
        }
        for (int u = 0; u < n; u++) {
            for (Edge e : grafo.adj(u)) {
                int v = GraphUtils.outroExtremo(e, u);
                if (e.getWeight() < 0) {
                    throw new IllegalArgumentException("capacidade negativa na aresta " + e);
                }
                if (u == v) {
                    continue;
                }
                if (cap[u][v] == 0 && cap[v][u] == 0) {
                    vizinhosResidual.get(u).add(v);
                    vizinhosResidual.get(v).add(u);
                }
                cap[u][v] += e.getWeight();
            }
        }
        executar();
    }

    private double residual(int u, int v) {
        return cap[u][v] - fluxo[u][v] + fluxo[v][u];
    }

    private void executar() {
        int n = cap.length;
        int[] pai = new int[n];
        while (true) {
            // BFS na rede residual
            Arrays.fill(pai, -1);
            pai[fonte] = fonte;
            ArrayDeque<Integer> fila = new ArrayDeque<>();
            fila.add(fonte);
            while (!fila.isEmpty() && pai[sumidouro] == -1) {
                int u = fila.poll();
                for (int v : vizinhosResidual.get(u)) {
                    if (pai[v] == -1 && residual(u, v) > 0) {
                        pai[v] = u;
                        fila.add(v);
                    }
                }
            }
            if (pai[sumidouro] == -1) {
                break; // não há caminho aumentante: o fluxo é máximo
            }
            // capacidade residual do caminho
            double cp = Double.POSITIVE_INFINITY;
            for (int v = sumidouro; v != fonte; v = pai[v]) {
                cp = Math.min(cp, residual(pai[v], v));
            }
            // aumenta o fluxo ao longo do caminho
            for (int v = sumidouro; v != fonte; v = pai[v]) {
                int u = pai[v];
                double cancelado = Math.min(cp, fluxo[v][u]);
                fluxo[v][u] -= cancelado;
                fluxo[u][v] += cp - cancelado;
            }
            fluxoMaximo += cp;
            caminhosAumentantes++;
        }
        // corte mínimo: vértices alcançáveis a partir da fonte na rede residual final
        ladoFonte = new boolean[n];
        for (int v = 0; v < n; v++) {
            ladoFonte[v] = pai[v] != -1;
        }
    }

    public double getFluxoMaximo() {
        return fluxoMaximo;
    }

    public int getCaminhosAumentantes() {
        return caminhosAumentantes;
    }

    /** Fluxo na aresta (u, v) da rede. */
    public double fluxo(int u, int v) {
        return fluxo[u][v];
    }

    /** Capacidade total do corte mínimo (S, T); pelo teorema do fluxo máximo / corte mínimo, igual ao fluxo. */
    public double capacidadeCorteMinimo() {
        double c = 0;
        for (int u = 0; u < cap.length; u++) {
            for (int v = 0; v < cap.length; v++) {
                if (ladoFonte[u] && !ladoFonte[v]) {
                    c += cap[u][v];
                }
            }
        }
        return c;
    }

    /** Confere as restrições de capacidade e de conservação de fluxo. */
    public boolean fluxoValido() {
        int n = cap.length;
        for (int u = 0; u < n; u++) {
            double saldo = 0;
            for (int v = 0; v < n; v++) {
                if (fluxo[u][v] < -1e-9 || fluxo[u][v] > cap[u][v] + 1e-9) {
                    return false;
                }
                saldo += fluxo[u][v] - fluxo[v][u];
            }
            if (u != fonte && u != sumidouro && Math.abs(saldo) > 1e-6) {
                return false;
            }
        }
        return true;
    }

    private String rotulo(int v) {
        return grafo.vertices().get(v).getLabel();
    }

    /** Fluxo em cada aresta (no máximo maxArestas listadas), fluxo máximo e corte mínimo. */
    public String relatorio(int maxArestas) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ford-Fulkerson (caminho aumentante por BFS: Edmonds-Karp) | fonte: ")
          .append(rotulo(fonte)).append(" | sumidouro: ").append(rotulo(sumidouro)).append('\n');
        sb.append(" aresta            fluxo / capacidade\n");
        int mostradas = 0;
        int total = 0;
        for (int u = 0; u < cap.length; u++) {
            for (int v = 0; v < cap.length; v++) {
                if (cap[u][v] > 0 || grafo.getEdge(u, v) != null && u != v) {
                    total++;
                    if (mostradas < maxArestas) {
                        sb.append(String.format("  %5s -> %-5s  %8s / %s%n", rotulo(u), rotulo(v),
                                GraphUtils.formatarPeso(fluxo[u][v]), GraphUtils.formatarPeso(cap[u][v])));
                        mostradas++;
                    }
                }
            }
        }
        if (mostradas < total) {
            sb.append("  ... (mais ").append(total - mostradas).append(" arestas)\n");
        }
        sb.append("Fluxo maximo: ").append(GraphUtils.formatarPeso(fluxoMaximo))
          .append(" (").append(caminhosAumentantes).append(" caminhos aumentantes)\n");
        StringBuilder s = new StringBuilder();
        int tamS = 0;
        for (int v = 0; v < cap.length; v++) {
            if (ladoFonte[v]) {
                tamS++;
                if (tamS <= 20) {
                    s.append(s.length() == 0 ? "" : ", ").append(rotulo(v));
                }
            }
        }
        if (tamS > 20) {
            s.append(", ... (").append(tamS).append(" vertices)");
        }
        sb.append("Corte minimo: S = {").append(s).append("}, capacidade = ")
          .append(GraphUtils.formatarPeso(capacidadeCorteMinimo())).append('\n');
        sb.append("Restricoes de capacidade e conservacao: ").append(fluxoValido() ? "ok" : "VIOLADAS").append('\n');
        return sb.toString();
    }

    public String relatorio() {
        return relatorio(Integer.MAX_VALUE);
    }
}
