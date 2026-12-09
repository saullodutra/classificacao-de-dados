package trie;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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
     * 1. Desce até o nó do fim do prefixo (buscarNo) -> O(L).
     * 2. Percorre a subárvore desse nó em profundidade (DFS), montando as
     *    palavras letra a letra. Como os filhos ficam num TreeMap, a DFS
     *    visita as letras em ordem e as palavras já saem ordenadas.
     *
     * Custo: O(L + tamanho da subárvore do prefixo). As palavras que não
     * começam com o prefixo nunca são visitadas.
     *
     * Prefixo vazio devolve todas as palavras; null é tratado como vazio.
     */
    public List<String> keysWithPrefix(String prefixo) {
        return keysWithPrefix(prefixo, Integer.MAX_VALUE);
    }

    /**
     * Igual ao keysWithPrefix, mas para depois de achar "limite" palavras
     * (as "limite" primeiras em ordem alfabética). Útil no auto-complete,
     * que só mostra algumas sugestões: não percorre a subárvore inteira.
     */
    public List<String> keysWithPrefix(String prefixo, int limite) {
        List<String> resultado = new ArrayList<>();
        String p = prefixo == null ? "" : prefixo;
        TrieNode no = buscarNo(p);
        if (no != null && limite > 0) {
            coletar(no, new StringBuilder(p), resultado, limite);
        }
        return resultado;
    }

    /**
     * DFS que guarda em "saida" as palavras da subárvore de "no".
     * "atual" contém as letras do caminho da raiz até "no".
     *
     * @return false quando o limite foi atingido (para interromper a busca)
     */
    private boolean coletar(TrieNode no, StringBuilder atual, List<String> saida, int limite) {
        if (no.isFimDePalavra()) {
            saida.add(atual.toString());
            if (saida.size() >= limite) {
                return false;
            }
        }
        for (Map.Entry<Character, TrieNode> filho : no.getFilhos().entrySet()) {
            atual.append(filho.getKey());
            boolean continua = coletar(filho.getValue(), atual, saida, limite);
            atual.deleteCharAt(atual.length() - 1); // desfaz a letra (backtracking)
            if (!continua) {
                return false;
            }
        }
        return true;
    }

    /**
     * Sugestões MAIS CURTAS primeiro: as "limite" palavras com o prefixo
     * de menor tamanho (empate em ordem alfabética).
     *
     * Usa busca em LARGURA (BFS, com fila) a partir do nó do prefixo:
     * a BFS visita a árvore nível por nível, e cada nível corresponde a
     * uma letra a mais. Por isso as palavras saem ordenadas por tamanho,
     * e dentro do mesmo tamanho em ordem alfabética (TreeMap). Ex.: para
     * "car" vem "car", "card", "care", "cars" antes de "career".
     */
    public List<String> sugestoesMaisCurtas(String prefixo, int limite) {
        List<String> resultado = new ArrayList<>();
        String p = prefixo == null ? "" : prefixo;
        TrieNode inicio = buscarNo(p);
        if (inicio == null || limite <= 0) {
            return resultado;
        }
        Deque<TrieNode> nos = new ArrayDeque<>();
        Deque<String> textos = new ArrayDeque<>();
        nos.add(inicio);
        textos.add(p);
        while (!nos.isEmpty()) {
            TrieNode no = nos.poll();
            String texto = textos.poll();
            if (no.isFimDePalavra()) {
                resultado.add(texto);
                if (resultado.size() >= limite) {
                    break;
                }
            }
            for (Map.Entry<Character, TrieNode> filho : no.getFilhos().entrySet()) {
                nos.add(filho.getValue());
                textos.add(texto + filho.getKey());
            }
        }
        return resultado;
    }

    /**
     * Maior palavra da Trie que é início do texto.
     * Ex.: texto "programmingx" -> "programming".
     *
     * Desce pelas letras do texto lembrando a última posição em que uma
     * palavra terminava. Para quando o caminho acaba ou o texto acaba.
     * Custo: O(L), L = tamanho do texto.
     *
     * @return a maior palavra, ou "" se nenhuma palavra é início do texto
     */
    public String longestPrefixOf(String texto) {
        if (texto == null) {
            return "";
        }
        TrieNode atual = raiz;
        int tamanhoMaior = 0;
        for (int i = 0; i < texto.length(); i++) {
            atual = atual.getFilho(texto.charAt(i));
            if (atual == null) {
                break; // o caminho acabou: nenhuma palavra maior é possível
            }
            if (atual.isFimDePalavra()) {
                tamanhoMaior = i + 1;
            }
        }
        return texto.substring(0, tamanhoMaior);
    }

    /**
     * Quantas palavras começam com o prefixo.
     * Conta os nós marcados como fim de palavra na subárvore do prefixo,
     * sem montar as palavras (mais leve que keysWithPrefix(...).size()).
     */
    public int countWithPrefix(String prefixo) {
        TrieNode no = buscarNo(prefixo == null ? "" : prefixo);
        return no == null ? 0 : contar(no);
    }

    private int contar(TrieNode no) {
        int total = no.isFimDePalavra() ? 1 : 0;
        for (TrieNode filho : no.getFilhos().values()) {
            total += contar(filho);
        }
        return total;
    }

    /**
     * Estatística do prefixo: para cada letra que pode vir depois dele,
     * quantas palavras continuam por aquela letra (ordem alfabética).
     * Ex.: com "car", "card", "care" e "cat", o prefixo "ca" dá {r=3, t=1}.
     * Mapa vazio se nenhuma palavra começa com o prefixo.
     */
    public Map<Character, Integer> contagemPorProximaLetra(String prefixo) {
        Map<Character, Integer> contagem = new TreeMap<>();
        TrieNode no = buscarNo(prefixo == null ? "" : prefixo);
        if (no != null) {
            for (Map.Entry<Character, TrieNode> filho : no.getFilhos().entrySet()) {
                contagem.put(filho.getKey(), contar(filho.getValue()));
            }
        }
        return contagem;
    }

    /**
     * Tamanho do maior trecho inicial do texto que existe como caminho na
     * Trie (mesmo que não seja palavra). Ex.: com "card", "caxyz" -> 2 ("ca").
     * Serve para mostrar ao usuário onde o prefixo digitado "saiu" do dicionário.
     */
    public int tamanhoDoCaminhoExistente(String texto) {
        if (texto == null) {
            return 0;
        }
        TrieNode atual = raiz;
        for (int i = 0; i < texto.length(); i++) {
            atual = atual.getFilho(texto.charAt(i));
            if (atual == null) {
                return i;
            }
        }
        return texto.length();
    }

    /**
     * PALAVRAS PARECIDAS ("você quis dizer...?"): palavras cuja distância de
     * edição (Levenshtein) até "palavra" é no máximo "maxDistancia".
     * Distância de edição = menor número de letras inseridas, removidas ou
     * trocadas para transformar uma palavra na outra (ex.: "computr" ->
     * "computer" = 1 inserção).
     *
     * Em vez de calcular a distância para cada palavra do dicionário, a
     * Trie permite calcular a tabela da programação dinâmica uma linha por
     * nó: a linha de um filho é calculada a partir da linha do pai, então
     * palavras com o mesmo prefixo reaproveitam as mesmas linhas. Se o
     * menor valor de uma linha já passa de maxDistancia, nenhuma palavra
     * abaixo daquele nó pode servir, e a subárvore inteira é descartada.
     *
     * @return até "limite" palavras, da menor para a maior distância
     *         (empate em ordem alfabética)
     */
    public List<String> palavrasParecidas(String palavra, int maxDistancia, int limite) {
        List<String> resultado = new ArrayList<>();
        if (palavra == null || maxDistancia < 0 || limite <= 0) {
            return resultado;
        }
        // linha inicial: distância de "" até cada prefixo de "palavra"
        int[] primeiraLinha = new int[palavra.length() + 1];
        for (int j = 0; j <= palavra.length(); j++) {
            primeiraLinha[j] = j;
        }
        // uma lista de candidatas para cada distância 0..maxDistancia
        List<List<String>> porDistancia = new ArrayList<>();
        for (int d = 0; d <= maxDistancia; d++) {
            porDistancia.add(new ArrayList<>());
        }
        for (Map.Entry<Character, TrieNode> filho : raiz.getFilhos().entrySet()) {
            buscarParecidas(filho.getValue(), filho.getKey(), new StringBuilder().append(filho.getKey()),
                    palavra, primeiraLinha, maxDistancia, porDistancia);
        }
        for (List<String> lista : porDistancia) {
            for (String p : lista) {
                if (resultado.size() >= limite) {
                    return resultado;
                }
                resultado.add(p);
            }
        }
        return resultado;
    }

    private void buscarParecidas(TrieNode no, char letra, StringBuilder atual, String palavra,
                                 int[] linhaAnterior, int maxDistancia, List<List<String>> porDistancia) {
        int colunas = palavra.length() + 1;
        int[] linha = new int[colunas];
        linha[0] = linhaAnterior[0] + 1;
        int menor = linha[0];
        for (int j = 1; j < colunas; j++) {
            int insercao = linha[j - 1] + 1;
            int remocao = linhaAnterior[j] + 1;
            int troca = linhaAnterior[j - 1] + (palavra.charAt(j - 1) == letra ? 0 : 1);
            linha[j] = Math.min(insercao, Math.min(remocao, troca));
            menor = Math.min(menor, linha[j]);
        }

        int distancia = linha[colunas - 1];
        if (no.isFimDePalavra() && distancia <= maxDistancia) {
            porDistancia.get(distancia).add(atual.toString());
        }
        if (menor <= maxDistancia) { // senão, poda: nada abaixo pode servir
            for (Map.Entry<Character, TrieNode> filho : no.getFilhos().entrySet()) {
                atual.append(filho.getKey());
                buscarParecidas(filho.getValue(), filho.getKey(), atual, palavra, linha, maxDistancia, porDistancia);
                atual.deleteCharAt(atual.length() - 1);
            }
        }
    }
}
