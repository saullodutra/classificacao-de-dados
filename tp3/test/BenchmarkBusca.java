import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import app.WordLoader;
import trie.Trie;

/**
 * Mede o tempo do auto-complete (as 10 primeiras palavras em ordem
 * alfabética com um prefixo) em três estruturas:
 *
 *   1. Trie                      -> keysWithPrefix(prefixo, 10): O(L + k)
 *   2. Lista comum (ArrayList)   -> percorre todas as palavras, filtra e ordena: O(n·L)
 *   3. Vetor ordenado            -> busca binária até o 1º candidato: O(L·log n + k)
 *
 * Depois mede a INSERÇÃO de 10.000 palavras novas mantendo a ordem: na
 * Trie custa O(L); no vetor ordenado é preciso deslocar os elementos, O(n).
 *
 * Uso:  java -cp out BenchmarkBusca [arquivo-de-palavras]
 * Sem arquivo (ou se ele não existir), gera 100.000 palavras aleatórias.
 */
public class BenchmarkBusca {

    private static final int CONSULTAS = 20_000;
    private static final int LIMITE = 10;

    public static void main(String[] args) throws IOException {
        Trie trie = new Trie();
        String origem;
        Path arquivo = Paths.get(args.length > 0 ? args[0] : "data/CambridgeWords.txt");
        if (Files.exists(arquivo)) {
            WordLoader.carregar(arquivo, trie);
            origem = arquivo.toString();
        } else {
            Random rnd = new Random(1);
            while (trie.size() < 100_000) {
                trie.insert(palavraAleatoria(rnd));
            }
            origem = "100.000 palavras aleatórias (arquivo " + arquivo + " não encontrado)";
        }

        List<String> lista = trie.keysWithPrefix("");     // todas as palavras
        List<String> desordenada = new ArrayList<>(lista);
        Collections.shuffle(desordenada, new Random(2));
        String[] ordenado = lista.toArray(new String[0]);  // já sai ordenada da Trie

        // consultas: prefixos de 1 a 4 letras tirados de palavras reais do dicionário
        Random rnd = new Random(3);
        String[] consultas = new String[CONSULTAS];
        for (int i = 0; i < CONSULTAS; i++) {
            String p = lista.get(rnd.nextInt(lista.size()));
            consultas[i] = p.substring(0, Math.min(p.length(), 1 + rnd.nextInt(4)));
        }

        // confere que as três dão a mesma resposta antes de medir
        for (int i = 0; i < 500; i++) {
            List<String> a = trie.keysWithPrefix(consultas[i], LIMITE);
            if (!a.equals(listaComum(desordenada, consultas[i])) || !a.equals(buscaBinaria(ordenado, consultas[i]))) {
                throw new AssertionError("resultados diferentes para " + consultas[i]);
            }
        }

        System.out.println("Dicionário: " + origem);
        System.out.println("Palavras: " + lista.size() + " | consultas: " + CONSULTAS
                + " | sugestões por consulta: " + LIMITE + "\n");
        System.out.println("AUTO-COMPLETE             tempo médio por consulta");
        medir("Trie (keysWithPrefix)", consultas, CONSULTAS, p -> trie.keysWithPrefix(p, LIMITE));
        medir("Vetor ordenado + binária", consultas, CONSULTAS, p -> buscaBinaria(ordenado, p));
        medir("Lista comum (varre tudo)", consultas, 300, p -> listaComum(desordenada, p));

        // ---- inserção de palavras novas, mantendo tudo ordenado
        Random r2 = new Random(4);
        Set<String> unicas = new LinkedHashSet<>();
        while (unicas.size() < 10_000) {
            String p = palavraAleatoria(r2) + "zq";           // não existe no dicionário
            if (!trie.contains(p)) unicas.add(p);
        }
        List<String> novas = new ArrayList<>(unicas);
        System.out.println("\nINSERIR 10.000 palavras novas (mantendo a ordem)   tempo médio por palavra");
        Trie copiaTrie = new Trie();
        for (String p : lista) copiaTrie.insert(p);
        long ini = System.nanoTime();
        for (String p : novas) copiaTrie.insert(p);
        System.out.printf("%-27s %10.2f µs%n", "Trie (insert)", (System.nanoTime() - ini) / 1e3 / novas.size());

        List<String> vetor = new ArrayList<>(lista);
        ini = System.nanoTime();
        for (String p : novas) {
            int pos = Collections.binarySearch(vetor, p);
            vetor.add(-pos - 1, p);                              // desloca os seguintes
        }
        System.out.printf("%-27s %10.2f µs%n", "Vetor ordenado (add)", (System.nanoTime() - ini) / 1e3 / novas.size());
        if (!copiaTrie.keysWithPrefix("").equals(vetor)) throw new AssertionError("inserção divergente");
    }

    interface Busca { List<String> buscar(String prefixo); }

    /** Executa "quantas" consultas 5 vezes e mostra o melhor tempo médio (a 1ª serve de aquecimento). */
    private static void medir(String nome, String[] consultas, int quantas, Busca busca) {
        long soma = 0;
        double melhor = Double.MAX_VALUE;
        for (int rodada = 0; rodada < 5; rodada++) {
            long inicio = System.nanoTime();
            for (int i = 0; i < quantas; i++) {
                soma += busca.buscar(consultas[i]).size();      // usa o resultado (evita otimização)
            }
            double media = (System.nanoTime() - inicio) / 1e3 / quantas;
            if (rodada > 0) melhor = Math.min(melhor, media);
        }
        System.out.printf("%-27s %10.2f µs%n", nome, melhor);
        if (soma < 0) System.out.println(soma);
    }

    /** Ingênuo: percorre a lista inteira, guarda quem começa com o prefixo e ordena. */
    private static List<String> listaComum(List<String> palavras, String prefixo) {
        List<String> achadas = new ArrayList<>();
        for (String p : palavras) {
            if (p.startsWith(prefixo)) achadas.add(p);
        }
        Collections.sort(achadas);
        return achadas.subList(0, Math.min(LIMITE, achadas.size()));
    }

    /** Busca binária pela 1ª palavra >= prefixo e lê as seguintes enquanto casarem. */
    private static List<String> buscaBinaria(String[] ordenado, String prefixo) {
        int i = Arrays.binarySearch(ordenado, prefixo);
        if (i < 0) i = -i - 1;
        List<String> achadas = new ArrayList<>();
        while (i < ordenado.length && achadas.size() < LIMITE && ordenado[i].startsWith(prefixo)) {
            achadas.add(ordenado[i++]);
        }
        return achadas;
    }

    private static String palavraAleatoria(Random rnd) {
        // letras com frequência aproximada do inglês, para os prefixos serem realistas
        String letras = "eeeeeeeeeeeettttttttaaaaaaaaooooooooiiiiiiinnnnnnnsssssshhhhhhrrrrrrddddllllcccuuummwwffggyyppbbvkjxqz";
        StringBuilder sb = new StringBuilder();
        int tamanho = 3 + rnd.nextInt(9);
        for (int i = 0; i < tamanho; i++) sb.append(letras.charAt(rnd.nextInt(letras.length())));
        return sb.toString();
    }
}
