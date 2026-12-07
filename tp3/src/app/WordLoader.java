package app;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import trie.Trie;

/**
 * Lê o arquivo de palavras (CambridgeWords) e insere cada palavra na Trie.
 *
 * Cada linha passa por 3 passos:
 *   1. extrairPalavra -> pega só a palavra da linha
 *   2. normalizar     -> minúsculas e sem espaços sobrando
 *   3. ehValida       -> descarta linhas vazias e caracteres estranhos
 *
 * Se o formato do CambridgeWords for diferente do esperado, basta
 * ajustar o método extrairPalavra.
 */
public class WordLoader {

    /** Letras de a-z, podendo ter hífen, apóstrofo ou espaço no meio (ex.: "ice cream", "don't"). */
    private static final Pattern PALAVRA_VALIDA = Pattern.compile("[a-z]+([ '\\-][a-z]+)*");

    /** Resultado do carregamento, para mostrar no menu. */
    public static class Resultado {
        public final int linhasLidas;
        public final int inseridas;
        public final int repetidas;
        public final int invalidas;
        public final long tempoMs;

        Resultado(int linhasLidas, int inseridas, int repetidas, int invalidas, long tempoMs) {
            this.linhasLidas = linhasLidas;
            this.inseridas = inseridas;
            this.repetidas = repetidas;
            this.invalidas = invalidas;
            this.tempoMs = tempoMs;
        }

        @Override
        public String toString() {
            return String.format(
                "Linhas lidas: %d | Palavras inseridas: %d | Repetidas: %d | Ignoradas: %d | Tempo: %d ms",
                linhasLidas, inseridas, repetidas, invalidas, tempoMs);
        }
    }

    /**
     * Carrega todas as palavras do arquivo para dentro da Trie.
     */
    public static Resultado carregar(Path arquivo, Trie trie) throws IOException {
        long inicio = System.currentTimeMillis();
        int linhas = 0, inseridas = 0, repetidas = 0, invalidas = 0;

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                linhas++;
                String palavra = normalizar(extrairPalavra(linha));
                if (!ehValida(palavra)) {
                    invalidas++;
                } else if (trie.insert(palavra)) {
                    inseridas++;
                } else {
                    repetidas++;
                }
            }
        }

        long tempo = System.currentTimeMillis() - inicio;
        return new Resultado(linhas, inseridas, repetidas, invalidas, tempo);
    }

    /**
     * Pega só a palavra de uma linha do arquivo.
     *
     * Funciona para:
     *   - uma palavra por linha:            "computer"
     *   - colunas separadas por TAB, ';' ou ',': "computer;noun;..."
     *     (fica com a primeira coluna)
     */
    static String extrairPalavra(String linha) {
        if (linha == null) {
            return "";
        }
        // remove BOM (caractere invisível no início de alguns arquivos UTF-8)
        linha = linha.replace("﻿", "");
        String[] colunas = linha.split("[\\t;,]", 2);
        return colunas[0];
    }

    /** Deixa a palavra em minúsculas e sem espaços sobrando. */
    static String normalizar(String palavra) {
        return palavra.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    /** true se a palavra só tem letras (e hífen/apóstrofo/espaço no meio). */
    static boolean ehValida(String palavra) {
        return !palavra.isEmpty() && PALAVRA_VALIDA.matcher(palavra).matches();
    }
}
