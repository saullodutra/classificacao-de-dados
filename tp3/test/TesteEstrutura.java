import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import app.WordLoader;
import trie.Trie;

/**
 * Testes da parte de estrutura (Saullo): insert, contains, delete, size e WordLoader.
 * Não precisa de biblioteca externa: é só compilar e rodar.
 *
 * Uso:  java -cp out TesteEstrutura
 */
public class TesteEstrutura {

    private static int passou = 0;
    private static int falhou = 0;

    public static void main(String[] args) throws IOException {
        System.out.println("=== Testes da estrutura da Trie ===\n");

        testeInsertEContains();
        testePrefixoNaoEhPalavra();
        testeInsertRepetido();
        testeEntradasInvalidas();
        testeDeleteSimples();
        testeDeleteMantemPalavrasDoMesmoCaminho();
        testeDeletePalavraQueEhPrefixo();
        testeDeleteInexistente();
        testeWordLoader();

        System.out.println("\nResultado: " + passou + " passaram, " + falhou + " falharam.");
        if (falhou > 0) {
            System.exit(1);
        }
    }

    private static void testeInsertEContains() {
        Trie t = new Trie();
        t.insert("car");
        t.insert("card");
        t.insert("care");
        verificar("contains encontra palavras inseridas",
                t.contains("car") && t.contains("card") && t.contains("care"));
        verificar("contains não encontra palavra não inserida", !t.contains("cat"));
        verificar("size conta 3 palavras", t.size() == 3);
    }

    private static void testePrefixoNaoEhPalavra() {
        Trie t = new Trie();
        t.insert("card");
        verificar("\"car\" tem caminho, mas não é palavra", !t.contains("car"));
        verificar("texto maior que a palavra não existe", !t.contains("cards"));
    }

    private static void testeInsertRepetido() {
        Trie t = new Trie();
        verificar("primeiro insert retorna true", t.insert("dog"));
        verificar("insert repetido retorna false", !t.insert("dog"));
        verificar("insert repetido não aumenta o size", t.size() == 1);
    }

    private static void testeEntradasInvalidas() {
        Trie t = new Trie();
        verificar("insert de null retorna false", !t.insert(null));
        verificar("insert de vazio retorna false", !t.insert(""));
        verificar("contains de vazio retorna false", !t.contains(""));
        verificar("delete de null retorna false", !t.delete(null));
        verificar("Trie continua vazia", t.isEmpty());
    }

    private static void testeDeleteSimples() {
        Trie t = new Trie();
        t.insert("sun");
        verificar("delete retorna true", t.delete("sun"));
        verificar("palavra some depois do delete", !t.contains("sun"));
        verificar("size volta para 0", t.size() == 0);
        verificar("nós inúteis são apagados", t.insert("sun") && t.contains("sun"));
    }

    private static void testeDeleteMantemPalavrasDoMesmoCaminho() {
        Trie t = new Trie();
        t.insert("car");
        t.insert("card");
        t.insert("care");
        t.delete("card");
        verificar("remover \"card\" mantém \"car\"", t.contains("car"));
        verificar("remover \"card\" mantém \"care\"", t.contains("care"));
        verificar("\"card\" foi removida", !t.contains("card"));
        verificar("size fica 2", t.size() == 2);
    }

    private static void testeDeletePalavraQueEhPrefixo() {
        Trie t = new Trie();
        t.insert("car");
        t.insert("card");
        t.delete("car");
        verificar("remover \"car\" mantém \"card\"", t.contains("card"));
        verificar("\"car\" foi removida", !t.contains("car"));
    }

    private static void testeDeleteInexistente() {
        Trie t = new Trie();
        t.insert("car");
        verificar("delete de palavra inexistente retorna false", !t.delete("cat"));
        verificar("delete de prefixo que não é palavra retorna false", !t.delete("ca"));
        verificar("size não muda", t.size() == 1);
    }

    private static void testeWordLoader() throws IOException {
        Path temp = Files.createTempFile("palavras", ".txt");
        Files.write(temp, List.of(
                "﻿Apple",            // BOM + maiúscula
                "  banana  ",             // espaços sobrando
                "",                       // linha vazia
                "ice cream",              // espaço no meio
                "don't",                  // apóstrofo
                "well-known",             // hífen
                "computer;noun;exemplo",  // colunas separadas por ;
                "run\tverb",              // colunas separadas por TAB
                "123abc",                 // inválida
                "apple"                   // repetida
        ));

        Trie t = new Trie();
        WordLoader.Resultado r = WordLoader.carregar(temp, t);
        Files.delete(temp);

        verificar("WordLoader lê 10 linhas", r.linhasLidas == 10);
        verificar("WordLoader insere 7 palavras", r.inseridas == 7 && t.size() == 7);
        verificar("WordLoader conta 1 repetida", r.repetidas == 1);
        verificar("WordLoader ignora 2 inválidas", r.invalidas == 2);
        verificar("WordLoader normaliza maiúsculas e BOM", t.contains("apple"));
        verificar("WordLoader pega a 1ª coluna", t.contains("computer") && t.contains("run"));
        verificar("WordLoader aceita espaço, apóstrofo e hífen",
                t.contains("ice cream") && t.contains("don't") && t.contains("well-known"));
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
