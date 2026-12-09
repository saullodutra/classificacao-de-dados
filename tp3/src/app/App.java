package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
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

    private static final int SUGESTOES_PADRAO = 10;

    /**
     * Opção 1: lista as palavras que começam com o prefixo.
     * O usuário escolhe quantas mostrar e a ordem (alfabética ou mais curtas
     * primeiro). Se nenhuma palavra começa com o prefixo, sugere palavras
     * parecidas (o prefixo pode ter sido digitado errado).
     */
    private void autoComplete() {
        String prefixo = lerTexto("Prefixo: ");
        if (prefixo.isEmpty()) {
            System.out.println("Nenhum prefixo digitado.");
            return;
        }
        int total = trie.countWithPrefix(prefixo);
        if (total == 0) {
            System.out.println("Nenhuma palavra começa com \"" + prefixo + "\".");
            mostrarOndeSaiuDoDicionario(prefixo);
            mostrarParecidas(prefixo);
            return;
        }
        int limite = lerInteiro("Quantas sugestões mostrar? (Enter = " + SUGESTOES_PADRAO + "): ",
                SUGESTOES_PADRAO, 1, 1000);
        int ordem = lerInteiro("Ordem: 1 - alfabética, 2 - mais curtas primeiro (Enter = 1): ", 1, 1, 2);

        long inicio = System.nanoTime();
        List<String> sugestoes = ordem == 1
                ? trie.keysWithPrefix(prefixo, limite)
                : trie.sugestoesMaisCurtas(prefixo, limite);
        long tempo = System.nanoTime() - inicio;

        System.out.println("Sugestões para \"" + prefixo + "\" ("
                + (ordem == 1 ? "ordem alfabética" : "mais curtas primeiro") + "):");
        for (int i = 0; i < sugestoes.size(); i++) {
            System.out.printf("  %2d. %s%n", i + 1, sugestoes.get(i));
        }
        System.out.printf("Mostrando %d de %d palavra(s) com esse prefixo. Busca em %.3f ms.%n",
                sugestoes.size(), total, tempo / 1e6);
    }

    /**
     * Opção 5: maior palavra do dicionário que é início do texto digitado.
     * Ex.: "programmingx" -> "programming".
     */
    private void maiorPrefixo() {
        String texto = lerTexto("Texto: ");
        if (texto.isEmpty()) {
            System.out.println("Nenhum texto digitado.");
            return;
        }
        String maior = trie.longestPrefixOf(texto);
        if (maior.isEmpty()) {
            System.out.println("Nenhuma palavra do dicionário é início de \"" + texto + "\".");
        } else if (maior.length() == texto.length()) {
            System.out.println("O texto inteiro \"" + texto + "\" já é uma palavra do dicionário.");
        } else {
            System.out.println("Maior palavra no início do texto: \"" + maior + "\"");
            System.out.println("Sobra depois dela: \"" + texto.substring(maior.length()) + "\"");
        }
    }

    /**
     * Opção 6: quantas palavras começam com o prefixo, a fatia do dicionário
     * que isso representa e como elas se dividem pela próxima letra.
     */
    private void estatisticas() {
        String prefixo = lerTexto("Prefixo (Enter = dicionário inteiro): ");
        if (trie.isEmpty()) {
            System.out.println("O dicionário está vazio.");
            return;
        }
        int total = trie.countWithPrefix(prefixo);
        String nome = "\"" + prefixo + "\"";
        if (total == 0) {
            System.out.println("Nenhuma palavra começa com " + nome + ".");
            mostrarOndeSaiuDoDicionario(prefixo);
            return;
        }

        if (prefixo.isEmpty()) {
            System.out.println("Total de palavras no dicionário: " + total);
        } else {
            System.out.printf("Palavras que começam com %s: %d (%.2f%% do dicionário)%n",
                    nome, total, 100.0 * total / trie.size());
        }
        if (trie.contains(prefixo)) {
            System.out.println("O próprio prefixo \"" + prefixo + "\" também é uma palavra.");
        }

        Map<Character, Integer> porLetra = trie.contagemPorProximaLetra(prefixo);
        if (porLetra.isEmpty()) {
            return; // nenhuma palavra continua depois do prefixo
        }
        int maior = porLetra.values().stream().max(Integer::compare).orElse(1);
        System.out.println("Próxima letra -> quantidade de palavras:");
        for (Map.Entry<Character, Integer> e : porLetra.entrySet()) {
            int barra = (int) Math.ceil(30.0 * e.getValue() / maior);
            System.out.printf("  %s  %6d  %s%n", exibirLetra(e.getKey()), e.getValue(), "#".repeat(barra));
        }
    }

    // ---------------------------------------------------- apoio das opções

    /** Mostra até onde o texto digitado existe como caminho na Trie. */
    private void mostrarOndeSaiuDoDicionario(String texto) {
        int ok = trie.tamanhoDoCaminhoExistente(texto);
        if (ok >= texto.length()) {
            return; // o caminho existe inteiro (não acontece se não há palavras abaixo)
        }
        if (ok == 0) {
            System.out.println("Nenhuma palavra começa com a letra '" + texto.charAt(0) + "'.");
        } else {
            System.out.println("O dicionário tem palavras começando com \"" + texto.substring(0, ok)
                    + "\", mas nenhuma continua com '" + texto.charAt(ok) + "'.");
        }
    }

    /** "Você quis dizer...?": palavras a até 2 letras de diferença. */
    private void mostrarParecidas(String texto) {
        List<String> parecidas = trie.palavrasParecidas(texto, 2, 5);
        if (!parecidas.isEmpty()) {
            System.out.println("Você quis dizer: " + String.join(", ", parecidas) + "?");
        }
    }

    /** Mostra o espaço de forma visível na lista de próximas letras. */
    private static String exibirLetra(char c) {
        return c == ' ' ? "' '" : " " + c + " ";
    }

    /** Lê um número; Enter (vazio) devolve o padrão; valores fora da faixa também. */
    private int lerInteiro(String pergunta, int padrao, int minimo, int maximo) {
        System.out.print(pergunta);
        String linha = entrada.nextLine().trim();
        if (linha.isEmpty()) {
            return padrao;
        }
        try {
            int valor = Integer.parseInt(linha);
            if (valor >= minimo && valor <= maximo) {
                return valor;
            }
        } catch (NumberFormatException e) {
            // cai no aviso abaixo
        }
        System.out.println("Valor inválido, usando " + padrao + ".");
        return padrao;
    }
}
