import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

import trie.Trie;

/**
 * Testes da parte de buscas (João): keysWithPrefix, sugestoesMaisCurtas,
 * longestPrefixOf, countWithPrefix, contagemPorProximaLetra e palavrasParecidas.
 *
 * Além dos casos fixos, o último teste compara cada busca com uma versão
 * "força bruta" (percorrendo a lista inteira de palavras) em milhares de
 * palavras e consultas aleatórias.
 *
 * Uso:  java -cp out TesteBusca
 */
public class TesteBusca {

    private static int passou = 0;
    private static int falhou = 0;

    public static void main(String[] args) {
        System.out.println("=== Testes das buscas da Trie ===\n");

        testeKeysWithPrefix();
        testeKeysWithPrefixLimite();
        testeSugestoesMaisCurtas();
        testeLongestPrefixOf();
        testeCountWithPrefix();
        testeBuscasDepoisDeRemover();
        testeContagemPorProximaLetra();
        testeTamanhoDoCaminhoExistente();
        testePalavrasParecidas();
        testePalavrasComEspacoHifenApostrofo();
        testeComparacaoComForcaBruta();

        System.out.println("\nResultado: " + passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    /** Trie com as palavras do exemplo dos slides. */
    private static Trie exemplo() {
        Trie t = new Trie();
        for (String p : new String[]{"car", "card", "care", "careful", "cars", "cat", "dog", "do"}) {
            t.insert(p);
        }
        return t;
    }

    private static void testeKeysWithPrefix() {
        Trie t = exemplo();
        verificar("keysWithPrefix(\"car\") em ordem alfabética",
                t.keysWithPrefix("car").equals(List.of("car", "card", "care", "careful", "cars")));
        verificar("o próprio prefixo entra se for palavra", t.keysWithPrefix("do").equals(List.of("do", "dog")));
        verificar("prefixo que é palavra completa sem continuação", t.keysWithPrefix("cat").equals(List.of("cat")));
        verificar("prefixo inexistente devolve lista vazia", t.keysWithPrefix("x").isEmpty());
        verificar("prefixo maior que as palavras devolve vazio", t.keysWithPrefix("cars-x").isEmpty());
        verificar("prefixo vazio devolve todas as palavras", t.keysWithPrefix("").size() == t.size());
        verificar("prefixo null é tratado como vazio", t.keysWithPrefix(null).size() == t.size());
        verificar("Trie vazia devolve lista vazia", new Trie().keysWithPrefix("a").isEmpty());
    }

    private static void testeKeysWithPrefixLimite() {
        Trie t = exemplo();
        verificar("limite 2 devolve as 2 primeiras", t.keysWithPrefix("car", 2).equals(List.of("car", "card")));
        verificar("limite maior que o total devolve todas", t.keysWithPrefix("car", 100).size() == 5);
        verificar("limite 0 devolve vazio", t.keysWithPrefix("car", 0).isEmpty());
    }

    private static void testeSugestoesMaisCurtas() {
        Trie t = exemplo();
        verificar("mais curtas primeiro (empate em ordem alfabética)",
                t.sugestoesMaisCurtas("car", 10).equals(List.of("car", "card", "care", "cars", "careful")));
        verificar("mais curtas com limite 3",
                t.sugestoesMaisCurtas("car", 3).equals(List.of("car", "card", "care")));
        verificar("mais curtas com prefixo inexistente", t.sugestoesMaisCurtas("z", 5).isEmpty());
    }

    private static void testeLongestPrefixOf() {
        Trie t = new Trie();
        for (String p : new String[]{"pro", "program", "programming", "a"}) {
            t.insert(p);
        }
        verificar("\"programmingx\" -> \"programming\"", t.longestPrefixOf("programmingx").equals("programming"));
        verificar("\"programmer\" -> \"program\"", t.longestPrefixOf("programmer").equals("program"));
        verificar("\"progr\" -> \"pro\" (caminho existe, mas só \"pro\" é palavra)",
                t.longestPrefixOf("progr").equals("pro"));
        verificar("texto igual a uma palavra devolve ela mesma", t.longestPrefixOf("program").equals("program"));
        verificar("\"pr\" -> \"\" (nenhuma palavra é início)", t.longestPrefixOf("pr").isEmpty());
        verificar("\"xyz\" -> \"\"", t.longestPrefixOf("xyz").isEmpty());
        verificar("\"apple\" -> \"a\" (palavra de 1 letra)", t.longestPrefixOf("apple").equals("a"));
        verificar("texto vazio e null devolvem \"\"",
                t.longestPrefixOf("").isEmpty() && t.longestPrefixOf(null).isEmpty());
    }

    private static void testeCountWithPrefix() {
        Trie t = exemplo();
        verificar("countWithPrefix(\"car\") = 5", t.countWithPrefix("car") == 5);
        verificar("countWithPrefix(\"ca\") = 6", t.countWithPrefix("ca") == 6);
        verificar("countWithPrefix(\"\") = size", t.countWithPrefix("") == t.size());
        verificar("countWithPrefix de prefixo inexistente = 0", t.countWithPrefix("zz") == 0);
        verificar("countWithPrefix(null) = size", t.countWithPrefix(null) == t.size());
    }

    private static void testeBuscasDepoisDeRemover() {
        Trie t = exemplo();
        t.delete("care");
        t.delete("car");
        verificar("após remover, keysWithPrefix não mostra as removidas",
                t.keysWithPrefix("car").equals(List.of("card", "careful", "cars")));
        verificar("após remover, countWithPrefix atualiza", t.countWithPrefix("car") == 3);
        verificar("após remover \"car\", longestPrefixOf(\"carx\") = \"\"", t.longestPrefixOf("carx").isEmpty());
        t.insert("car");
        verificar("após reinserir, longestPrefixOf(\"carx\") = \"car\"", t.longestPrefixOf("carx").equals("car"));
    }

    private static void testeContagemPorProximaLetra() {
        Trie t = exemplo();
        Map<Character, Integer> m = t.contagemPorProximaLetra("ca");
        verificar("próximas letras de \"ca\": r=5, t=1", m.equals(Map.of('r', 5, 't', 1)));
        verificar("próximas letras de \"cat\": nenhuma", t.contagemPorProximaLetra("cat").isEmpty());
        verificar("próximas letras de prefixo inexistente: nenhuma", t.contagemPorProximaLetra("q").isEmpty());
        int soma = t.contagemPorProximaLetra("").values().stream().mapToInt(Integer::intValue).sum();
        verificar("soma por primeira letra = size", soma == t.size());
    }

    private static void testeTamanhoDoCaminhoExistente() {
        Trie t = exemplo();
        verificar("\"caxyz\" existe até \"ca\" (2)", t.tamanhoDoCaminhoExistente("caxyz") == 2);
        verificar("\"card\" existe inteiro (4)", t.tamanhoDoCaminhoExistente("card") == 4);
        verificar("\"zebra\" não existe (0)", t.tamanhoDoCaminhoExistente("zebra") == 0);
    }

    private static void testePalavrasParecidas() {
        Trie t = new Trie();
        for (String p : new String[]{"computer", "compute", "commuter", "compost", "cat", "cut", "cot", "coat"}) {
            t.insert(p);
        }
        verificar("\"computr\" sugere \"compute\" e \"computer\" (distância 1)",
                t.palavrasParecidas("computr", 1, 10).equals(List.of("compute", "computer")));
        verificar("distância 0 devolve só a própria palavra", t.palavrasParecidas("cat", 0, 10).equals(List.of("cat")));
        verificar("ordem por distância: \"cat\" (0) antes de \"coat\", \"cot\", \"cut\" (1)",
                t.palavrasParecidas("cat", 1, 10).equals(List.of("cat", "coat", "cot", "cut")));
        verificar("limite de quantidade é respeitado", t.palavrasParecidas("cat", 1, 2).equals(List.of("cat", "coat")));
        verificar("nada parecido devolve vazio", t.palavrasParecidas("zzzzzz", 2, 10).isEmpty());
        verificar("entradas inválidas devolvem vazio",
                t.palavrasParecidas(null, 1, 5).isEmpty() && t.palavrasParecidas("cat", -1, 5).isEmpty());
    }

    private static void testePalavrasComEspacoHifenApostrofo() {
        Trie t = new Trie();
        for (String p : new String[]{"ice", "ice cream", "ice-cold", "don't", "done"}) {
            t.insert(p);
        }
        verificar("auto-complete inclui palavras com espaço e hífen",
                t.keysWithPrefix("ice").equals(List.of("ice", "ice cream", "ice-cold")));
        verificar("longestPrefixOf com espaço: \"ice creamy\" -> \"ice cream\"",
                t.longestPrefixOf("ice creamy").equals("ice cream"));
        verificar("auto-complete com apóstrofo", t.keysWithPrefix("don").equals(List.of("don't", "done")));
    }

    /**
     * Compara as buscas da Trie com versões ingênuas sobre uma lista ordenada,
     * em 3.000 palavras aleatórias (alfabeto pequeno, para haver muitos
     * prefixos em comum) e 2.000 consultas, com inserções e remoções no meio.
     */
    private static void testeComparacaoComForcaBruta() {
        Random rnd = new Random(2026);
        Trie t = new Trie();
        TreeSet<String> ref = new TreeSet<>();
        for (int i = 0; i < 3000; i++) {
            String p = aleatoria(rnd, 1 + rnd.nextInt(8));
            t.insert(p);
            ref.add(p);
        }
        for (int i = 0; i < 300; i++) {          // algumas remoções
            String p = aleatoria(rnd, 1 + rnd.nextInt(8));
            t.delete(p);
            ref.remove(p);
        }

        boolean keys = true, curtas = true, conta = true, maior = true, parecidas = true;
        for (int q = 0; q < 2000; q++) {
            String prefixo = aleatoria(rnd, rnd.nextInt(5));
            List<String> esperado = new ArrayList<>();
            for (String p : ref) if (p.startsWith(prefixo)) esperado.add(p);

            keys &= t.keysWithPrefix(prefixo).equals(esperado);
            int lim = 1 + rnd.nextInt(10);
            keys &= t.keysWithPrefix(prefixo, lim).equals(esperado.subList(0, Math.min(lim, esperado.size())));
            conta &= t.countWithPrefix(prefixo) == esperado.size();

            List<String> porTamanho = new ArrayList<>(esperado);
            porTamanho.sort(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));
            curtas &= t.sugestoesMaisCurtas(prefixo, lim)
                    .equals(porTamanho.subList(0, Math.min(lim, porTamanho.size())));

            String texto = aleatoria(rnd, rnd.nextInt(10));
            String maiorEsperado = "";
            for (String p : ref) if (texto.startsWith(p) && p.length() > maiorEsperado.length()) maiorEsperado = p;
            maior &= t.longestPrefixOf(texto).equals(maiorEsperado);

            if (q < 300) {                        // Levenshtein força bruta é mais lento
                String alvo = aleatoria(rnd, 1 + rnd.nextInt(7));
                int d = rnd.nextInt(3);
                List<String> esperadas = new ArrayList<>();
                for (int dist = 0; dist <= d; dist++)
                    for (String p : ref) if (levenshtein(alvo, p) == dist) esperadas.add(p);
                int limP = 1 + rnd.nextInt(20);
                parecidas &= t.palavrasParecidas(alvo, d, limP)
                        .equals(esperadas.subList(0, Math.min(limP, esperadas.size())));
            }
        }
        verificar("keysWithPrefix igual à força bruta (2.000 consultas)", keys);
        verificar("sugestoesMaisCurtas igual à força bruta", curtas);
        verificar("countWithPrefix igual à força bruta", conta);
        verificar("longestPrefixOf igual à força bruta", maior);
        verificar("palavrasParecidas igual à força bruta (300 consultas)", parecidas);
        verificar("size igual ao conjunto de referência", t.size() == ref.size());
    }

    private static String aleatoria(Random rnd, int tamanho) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tamanho; i++) sb.append((char) ('a' + rnd.nextInt(4)));
        return sb.toString();
    }

    /** Distância de edição clássica (tabela completa), usada só como referência. */
    private static int levenshtein(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;
        for (int i = 1; i <= a.length(); i++)
            for (int j = 1; j <= b.length(); j++)
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1),
                        d[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1));
        return d[a.length()][b.length()];
    }

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            passou++;
            System.out.println("[OK]    " + descricao);
        } else {
            falhou++;
            System.out.println("[FALHA] " + descricao);
        }
    }
}
