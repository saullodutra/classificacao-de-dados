package trie;

import java.util.Map;
import java.util.TreeMap;

/**
 * Nó da Trie.
 *
 * Cada nó representa UMA letra dentro de um caminho da árvore.
 * Exemplo: a palavra "cat" ocupa o caminho raiz -> 'c' -> 'a' -> 't'.
 *
 * Os filhos ficam em um TreeMap (letra -> nó filho). O TreeMap mantém
 * as letras em ordem alfabética, então qualquer busca que percorra os
 * filhos já devolve as palavras ordenadas (útil para o auto-complete).
 */
public class TrieNode {

    /** Filhos deste nó: cada letra aponta para o próximo nó do caminho. */
    private final Map<Character, TrieNode> filhos = new TreeMap<>();

    /** true se uma palavra termina exatamente neste nó. */
    private boolean fimDePalavra;

    /** Retorna o filho ligado à letra c, ou null se não existir. */
    public TrieNode getFilho(char c) {
        return filhos.get(c);
    }

    /** Retorna o filho ligado à letra c, criando-o se ainda não existir. */
    public TrieNode getOuCriaFilho(char c) {
        return filhos.computeIfAbsent(c, k -> new TrieNode());
    }

    /** Remove o filho ligado à letra c. */
    public void removeFilho(char c) {
        filhos.remove(c);
    }

    /** Todos os filhos, em ordem alfabética das letras. */
    public Map<Character, TrieNode> getFilhos() {
        return filhos;
    }

    /** true se este nó não tem nenhum filho (é uma folha). */
    public boolean semFilhos() {
        return filhos.isEmpty();
    }

    public boolean isFimDePalavra() {
        return fimDePalavra;
    }

    public void setFimDePalavra(boolean fimDePalavra) {
        this.fimDePalavra = fimDePalavra;
    }
}
