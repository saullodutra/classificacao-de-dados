package trie;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Trie (árvore de prefixos) para guardar palavras.
 *
 * Ideia principal: palavras que começam igual compartilham o mesmo
 * caminho na árvore. "car", "card" e "care" usam os mesmos nós c -> a -> r,
 * e só se separam depois. Por isso achar todas as palavras de um prefixo
 * é rápido: basta descer até o fim do prefixo e olhar o que tem abaixo.
 *
 * Custo de insert/contains/delete: O(L), onde L = tamanho da palavra
 * (não depende de quantas palavras existem na árvore).
 *
 * Divisão do trabalho:
 *   - Saullo: insert, contains, delete, size  (construção e manutenção)
 *   - João:   keysWithPrefix, longestPrefixOf, countWithPrefix (buscas)
 */
public class Trie {

    private final TrieNode raiz = new TrieNode();
    private int tamanho; // quantidade de palavras guardadas

    // =====================================================================
    // PARTE DO SAULLO
    // =====================================================================

    /**
     * Insere uma palavra na Trie.
     *
     * Desce letra por letra, criando os nós que ainda não existem.
     * No último nó, marca que uma palavra termina ali.
     *
     * @return true se a palavra é nova; false se já existia (ou é inválida)
     */
    public boolean insert(String palavra) {
        if (palavra == null || palavra.isEmpty()) {
            return false;
        }
        TrieNode atual = raiz;
        for (char c : palavra.toCharArray()) {
            atual = atual.getOuCriaFilho(c);
        }
        if (atual.isFimDePalavra()) {
            return false; // palavra repetida: não conta de novo
        }
        atual.setFimDePalavra(true);
        tamanho++;
        return true;
    }

    /**
     * Verifica se a palavra existe na Trie.
     *
     * Não basta o caminho existir: o último nó precisa estar marcado
     * como fim de palavra. Ex.: se só "card" foi inserida, "car" tem
     * caminho, mas NÃO é palavra.
     */
    public boolean contains(String palavra) {
        if (palavra == null || palavra.isEmpty()) {
            return false;
        }
        TrieNode no = buscarNo(palavra);
        return no != null && no.isFimDePalavra();
    }

    /**
     * Remove uma palavra da Trie.
     *
     * 1. Desmarca o "fim de palavra" no último nó.
     * 2. Na volta da recursão, apaga os nós que ficaram inúteis
     *    (sem filhos e sem ser fim de outra palavra).
     *
     * Ex.: com "car" e "card", remover "card" apaga só o nó 'd';
     * os nós c -> a -> r continuam, porque "car" ainda usa eles.
     *
     * @return true se a palavra existia e foi removida
     */
    public boolean delete(String palavra) {
        if (!contains(palavra)) {
            return false;
        }
        deleteRec(raiz, palavra, 0);
        tamanho--;
        return true;
    }

    /**
     * Parte recursiva da remoção.
     *
     * @return true se o nó "no" ficou inútil e pode ser apagado pelo pai
     */
    private boolean deleteRec(TrieNode no, String palavra, int i) {
        if (i == palavra.length()) {
            no.setFimDePalavra(false);
        } else {
            char c = palavra.charAt(i);
            TrieNode filho = no.getFilho(c);
            if (deleteRec(filho, palavra, i + 1)) {
                no.removeFilho(c);
            }
        }
        // a raiz nunca é apagada
        return no != raiz && !no.isFimDePalavra() && no.semFilhos();
    }

    /** Quantidade de palavras guardadas na Trie. */
    public int size() {
        return tamanho;
    }

    /** true se a Trie não tem nenhuma palavra. */
    public boolean isEmpty() {
        return tamanho == 0;
    }

    // =====================================================================
    // FUNÇÃO DE APOIO (pode ser usada pelos dois)
    // =====================================================================

    /**
     * Desce pela Trie seguindo as letras do texto e devolve o nó onde
     * o caminho termina, ou null se o caminho não existir.
     *
     * João: use este método em keysWithPrefix e countWithPrefix para
     * chegar ao nó do fim do prefixo.
     */
    protected TrieNode buscarNo(String texto) {
        TrieNode atual = raiz;
        for (char c : texto.toCharArray()) {
            atual = atual.getFilho(c);
            if (atual == null) {
                return null;
            }
        }
        return atual;
    }

    /** Acesso à raiz (para os métodos de busca). */
    protected TrieNode getRaiz() {
        return raiz;
    }

    // =====================================================================
    // PARTE DO JOÃO — buscas por prefixo
    // =====================================================================

    /**
     * AUTO-COMPLETE: todas as palavras que começam com o prefixo,
     * em ordem alfabética.
     *
     * 1. Desce até o nó do fim do prefixo (buscarNo).
     * 2. Percorre tudo o que está abaixo desse nó, montando as palavras.
     *    Como os filhos ficam num TreeMap, as palavras já saem em ordem
     *    alfabética.
     */
    public List<String> keysWithPrefix(String prefixo) {
        List<String> resultado = new ArrayList<>();
        TrieNode no = buscarNo(prefixo);
        if (no != null) {
            coletar(no, prefixo, resultado);
        }
        return resultado;
    }

    /** Guarda em "saida" todas as palavras abaixo de "no" (inclusive ele). */
    private void coletar(TrieNode no, String atual, List<String> saida) {
        if (no.isFimDePalavra()) {
            saida.add(atual);
        }
        for (Map.Entry<Character, TrieNode> filho : no.getFilhos().entrySet()) {
            coletar(filho.getValue(), atual + filho.getKey(), saida);
        }
    }

    /**
     * Maior palavra da Trie que é início do texto.
     * Ex.: texto "programmingx" -> "programming".
     *
     * Desce pelas letras do texto e guarda a última posição em que uma
     * palavra terminava. Para quando o caminho acaba.
     *
     * @return a maior palavra, ou "" se nenhuma palavra é início do texto
     */
    public String longestPrefixOf(String texto) {
        TrieNode atual = raiz;
        int tamanhoMaior = 0;
        for (int i = 0; i < texto.length(); i++) {
            atual = atual.getFilho(texto.charAt(i));
            if (atual == null) {
                break;
            }
            if (atual.isFimDePalavra()) {
                tamanhoMaior = i + 1;
            }
        }
        return texto.substring(0, tamanhoMaior);
    }

    /** Quantas palavras começam com o prefixo. */
    public int countWithPrefix(String prefixo) {
        return keysWithPrefix(prefixo).size();
    }
}
