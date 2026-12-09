import java.util.List;

import trie.Trie;

/**
 * Testes da parte de buscas (João): keysWithPrefix, longestPrefixOf e countWithPrefix.
 *
 * Uso:  java -cp out TesteBusca
 */
public class TesteBusca {

    private static int passou = 0;
    private static int falhou = 0;

    public static void main(String[] args) {
        System.out.println("=== Testes das buscas da Trie ===\n");

        testeKeysWithPrefix();
        testeLongestPrefixOf();
        testeCountWithPrefix();

        System.out.println("\nResultado: " + passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static Trie exemplo() {
        Trie t = new Trie();
        for (String p : new String[]{"car", "card", "care", "cars", "cat", "dog"}) {
            t.insert(p);
        }
        return t;
    }

    private static void testeKeysWithPrefix() {
        Trie t = exemplo();
        verificar("keysWithPrefix(\"car\") em ordem alfabética",
                t.keysWithPrefix("car").equals(List.of("car", "card", "care", "cars")));
        verificar("keysWithPrefix(\"ca\") inclui \"cat\"", t.keysWithPrefix("ca").contains("cat"));
        verificar("prefixo inexistente devolve lista vazia", t.keysWithPrefix("x").isEmpty());
        t.delete("card");
        verificar("palavra removida não aparece", !t.keysWithPrefix("car").contains("card"));
    }

    private static void testeLongestPrefixOf() {
        Trie t = new Trie();
        t.insert("program");
        t.insert("programming");
        verificar("\"programmingx\" -> \"programming\"", t.longestPrefixOf("programmingx").equals("programming"));
        verificar("\"programmer\" -> \"program\"", t.longestPrefixOf("programmer").equals("program"));
        verificar("\"prog\" -> \"\" (nenhuma palavra é início)", t.longestPrefixOf("prog").isEmpty());
    }

    private static void testeCountWithPrefix() {
        Trie t = exemplo();
        verificar("countWithPrefix(\"car\") = 4", t.countWithPrefix("car") == 4);
        verificar("countWithPrefix(\"ca\") = 5", t.countWithPrefix("ca") == 5);
        verificar("countWithPrefix(\"z\") = 0", t.countWithPrefix("z") == 0);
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
