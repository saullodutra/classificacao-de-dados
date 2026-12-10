package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

import trie.Trie;

/**
 * Menu da aplicação no terminal.
 *
 * Uso:  java -cp out app.App [caminho-do-arquivo]
 * Se nenhum caminho for passado, usa data/CambridgeWords.txt
 *
 * Opções:
 *   1 - Auto-complete por prefixo      (João)
 *   2 - Verificar se a palavra existe  (Saullo)
 *   3 - Adicionar palavra              (Saullo)
 *   4 - Remover palavra                (Saullo)
 *   5 - Maior prefixo válido           (João)
 *   6 - Estatísticas por prefixo       (João)
 *   0 - Sair
 */
public class App {

    private static final String ARQUIVO_PADRAO = "data/CambridgeWords.txt";

    private final Trie trie = new Trie();
    private final Scanner entrada = new Scanner(System.in);

    public static void main(String[] args) {
        String caminho = args.length > 0 ? args[0] : ARQUIVO_PADRAO;
        new App().executar(Paths.get(caminho));
    }

    private void executar(Path arquivo) {
        System.out.println("=========================================");
        System.out.println("   AUTO-COMPLETE COM TRIE  -  TP3 ACD");
        System.out.println("=========================================");
        carregarArquivo(arquivo);

        int opcao;
        do {
            mostrarMenu();
            opcao = lerOpcao();
            System.out.println();
            switch (opcao) {
                case 1 -> autoComplete();
                case 2 -> verificarPalavra();
                case 3 -> adicionarPalavra();
                case 4 -> removerPalavra();
                case 5 -> maiorPrefixo();
                case 6 -> estatisticas();
                case 0 -> System.out.println("Até mais!");
                default -> System.out.println("Opção inválida. Tente de novo.");
            }
        } while (opcao != 0);
    }

    private void carregarArquivo(Path arquivo) {
        if (!Files.exists(arquivo)) {
            System.out.println("Arquivo não encontrado: " + arquivo);
            System.out.println("A Trie começa vazia. Use a opção 3 para adicionar palavras.");
            return;
        }
        System.out.println("Carregando palavras de " + arquivo + " ...");
        try {
            WordLoader.Resultado r = WordLoader.carregar(arquivo, trie);
            System.out.println(r);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("----------- MENU (" + trie.size() + " palavras) -----------");
        System.out.println(" 1 - Auto-complete (sugestões por prefixo)");
        System.out.println(" 2 - Verificar se uma palavra existe");
        System.out.println(" 3 - Adicionar palavra");
        System.out.println(" 4 - Remover palavra");
        System.out.println(" 5 - Maior prefixo válido de um texto");
        System.out.println(" 6 - Estatísticas por prefixo");
        System.out.println(" 0 - Sair");
        System.out.print("Escolha: ");
    }

    private int lerOpcao() {
        String linha = entrada.nextLine().trim();
        try {
            return Integer.parseInt(linha);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Lê um texto do usuário já normalizado (minúsculas, sem espaços sobrando). */
    private String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return WordLoader.normalizar(entrada.nextLine());
    }

    // =====================================================================
    // OPÇÕES DO SAULLO
    // =====================================================================

    private void verificarPalavra() {
        String palavra = lerTexto("Palavra: ");
        if (palavra.isEmpty()) {
            System.out.println("Nenhuma palavra digitada.");
        } else if (trie.contains(palavra)) {
            System.out.println("\"" + palavra + "\" EXISTE no dicionário.");
        } else {
            System.out.println("\"" + palavra + "\" NÃO existe no dicionário.");
        }
    }

    private void adicionarPalavra() {
        String palavra = lerTexto("Palavra para adicionar: ");
        if (!WordLoader.ehValida(palavra)) {
            System.out.println("Palavra inválida. Use apenas letras (pode ter hífen, apóstrofo ou espaço no meio).");
        } else if (trie.insert(palavra)) {
            System.out.println("\"" + palavra + "\" adicionada. Total: " + trie.size());
        } else {
            System.out.println("\"" + palavra + "\" já estava no dicionário.");
        }
    }

    private void removerPalavra() {
        String palavra = lerTexto("Palavra para remover: ");
        if (trie.delete(palavra)) {
            System.out.println("\"" + palavra + "\" removida. Total: " + trie.size());
        } else {
            System.out.println("\"" + palavra + "\" não está no dicionário.");
        }
    }

    // =====================================================================
    // OPÇÕES DO JOÃO — buscas por prefixo
    // =====================================================================

    /** Quantas sugestões o auto-complete mostra. */
    private static final int MAX_SUGESTOES = 10;

    /** Opção 1: mostra as palavras que começam com o prefixo. */
    private void autoComplete() {
        String prefixo = lerTexto("Prefixo: ");
        if (prefixo.isEmpty()) {
            System.out.println("Nenhum prefixo digitado.");
            return;
        }
        List<String> palavras = trie.keysWithPrefix(prefixo);
        if (palavras.isEmpty()) {
            System.out.println("Nenhuma palavra começa com \"" + prefixo + "\".");
            return;
        }
        int mostrar = Math.min(MAX_SUGESTOES, palavras.size());
        System.out.println("Sugestões para \"" + prefixo + "\":");
        for (int i = 0; i < mostrar; i++) {
            System.out.println("  " + palavras.get(i));
        }
        System.out.println("(" + mostrar + " de " + palavras.size() + " palavras)");
    }

    /** Opção 5: maior palavra do dicionário que é início do texto. */
    private void maiorPrefixo() {
        String texto = lerTexto("Texto: ");
        String maior = trie.longestPrefixOf(texto);
        if (maior.isEmpty()) {
            System.out.println("Nenhuma palavra do dicionário é início de \"" + texto + "\".");
        } else {
            System.out.println("Maior palavra no início de \"" + texto + "\": \"" + maior + "\"");
        }
    }

    /** Opção 6: quantas palavras começam com o prefixo. */
    private void estatisticas() {
        String prefixo = lerTexto("Prefixo: ");
        int total = trie.countWithPrefix(prefixo);
        System.out.println(total + " palavra(s) começam com \"" + prefixo + "\".");
    }
}
