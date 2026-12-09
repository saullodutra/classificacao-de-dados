# Conteúdo dos slides — parte do João

Roteiro dos slides sobre o problema, os requisitos e as buscas por prefixo.
Ordem sugerida na apresentação (cobre o que o enunciado pede: requisitos, projeto da solução
e solução construída): slides 1 a 4 do João (problema, requisitos, por que Trie, projeto) →
slides do Saullo (estrutura) → slides 5 a 10 do João (buscas e resultados) → demonstração.

---

## Slide 1 — O problema

- Ao digitar o começo de uma palavra, queremos **sugestões** imediatas (teclado do celular,
  barra de busca, editor de código)
- Base: palavras em inglês do arquivo **CambridgeWords**
- Pergunta central: **como achar rápido todas as palavras que começam com um prefixo?**

**Fala:** "Numa lista comum, para achar as palavras que começam com 'car', precisaríamos
comparar o prefixo com todas as palavras do dicionário, a cada letra digitada."

---

## Slide 2 — Requisitos

**Funcionais**
- RF1: carregar as palavras do CambridgeWords
- RF2: sugerir palavras a partir de um prefixo (auto-complete)
- RF3: verificar, adicionar e remover palavras
- RF4: encontrar a maior palavra válida no início de um texto
- RF5: contar e mostrar estatísticas das palavras de um prefixo
- RF6: sugerir palavras parecidas quando o prefixo não existe ("você quis dizer...?")

**Não funcionais**
- RNF1: resposta instantânea para o usuário (microssegundos por consulta)
- RNF2: Java puro, sem bibliotecas externas; roda no terminal
- RNF3: testes automáticos para cada operação

---

## Slide 3 — Por que Trie?

| Operação | Lista comum | Vetor ordenado | **Trie** |
|---|---|---|---|
| Palavras com um prefixo | O(n·L) | O(L·log n + k) | **O(L + subárvore)** |
| Inserir mantendo a ordem | O(1) (sem ordem) | O(n) (desloca) | **O(L)** |
| Maior palavra no início de um texto | O(n·L) | várias buscas binárias | **O(L), uma descida** |

n = palavras no dicionário, L = tamanho da palavra/prefixo, k = sugestões

- Na Trie, o custo depende do **tamanho do prefixo**, não do tamanho do dicionário
- Palavras com o mesmo começo compartilham o caminho: o prefixo leva direto à subárvore das respostas

---

## Slide 4 — Projeto da solução (classes)

```mermaid
classDiagram
    direction LR
    class App {
        -Trie trie
        +main(args)
        -autoComplete()
        -verificarPalavra()
        -adicionarPalavra()
        -removerPalavra()
        -maiorPrefixo()
        -estatisticas()
    }
    class WordLoader {
        +carregar(arquivo, trie) Resultado
        ~normalizar(palavra) String
        ~ehValida(palavra) boolean
    }
    class Trie {
        -TrieNode raiz
        -int tamanho
        +insert(palavra) boolean
        +contains(palavra) boolean
        +delete(palavra) boolean
        +size() int
        +keysWithPrefix(prefixo, limite) List~String~
        +sugestoesMaisCurtas(prefixo, limite) List~String~
        +longestPrefixOf(texto) String
        +countWithPrefix(prefixo) int
        +palavrasParecidas(palavra, maxDist, limite) List~String~
    }
    class TrieNode {
        -Map~Character, TrieNode~ filhos
        -boolean fimDePalavra
    }
    App --> Trie : usa
    App ..> WordLoader : carrega o arquivo
    WordLoader ..> Trie : insere as palavras
    Trie *-- "1" TrieNode : raiz
    TrieNode *-- "0..*" TrieNode : filhos
```

- **Camadas:** `trie` (estrutura de dados, não sabe nada de arquivo ou menu) e `app`
  (leitura do arquivo e interação no terminal)
- `Trie` **tem** uma raiz; cada `TrieNode` **tem** vários filhos (composição recursiva)
- Divisão do trabalho: Saullo → construção e manutenção (`insert`, `contains`, `delete`,
  `WordLoader`); João → buscas por prefixo e opções 1, 5 e 6 do menu
- Fluxo: `App` → `WordLoader.carregar` (CambridgeWords → Trie) → menu → métodos da `Trie`

**Fala:** "Separar a estrutura da aplicação permite testar a Trie sozinha, sem menu e sem arquivo."

---

## Slide 5 — Auto-complete (`keysWithPrefix`)

1. **Desce** pelas letras do prefixo até o nó do fim (`buscarNo`) → O(L)
2. Percorre a **subárvore** desse nó em profundidade (DFS), montando as palavras
3. Como os filhos estão num `TreeMap`, as palavras **já saem em ordem alfabética**
4. Com **limite** (ex.: 10 sugestões), a DFS **para** assim que acha 10 palavras

**Desenho:** Trie com `car`, `card`, `care`, `careful`, `cars`, `cat`; destacar o caminho
c → a → r e a subárvore abaixo de `r`.

**Fala:** "As palavras que não começam com 'car' nunca são visitadas."

---

## Slide 6 — Ordenar e limitar as sugestões

- **Ordem alfabética:** DFS (usa recursão, como uma pilha)
- **Mais curtas primeiro:** BFS (usa uma **fila**) → visita a árvore **nível por nível**;
  cada nível é uma letra a mais, então as palavras saem por tamanho
- Exemplo para `car`:
  - alfabética: car, card, care, careful, cars
  - mais curtas: car, card, care, cars, careful

**Fala:** "Mudar de DFS para BFS muda a ordem das sugestões sem precisar ordenar nada depois."

---

## Slide 7 — Maior prefixo válido (`longestPrefixOf`)

- Desce pelas letras do **texto** e lembra a **última posição** onde uma palavra terminava
- Para quando o caminho acaba
- Ex.: `programmingx` → `programming`; `programmer` → `program`
- Custo: **O(L)**, uma única descida

**Uso real:** separar palavras de um texto sem espaços, tabelas de roteamento (maior prefixo de
um endereço IP).

---

## Slide 8 — Contagem e estatísticas (`countWithPrefix`)

- Conta os nós marcados como fim de palavra na subárvore, **sem montar as palavras**
- A opção 6 mostra também quantas palavras continuam por **cada próxima letra**

```
Palavras que começam com "ca": ... (x% do dicionário)
Próxima letra -> quantidade de palavras:
   r   ....  ##############################
   t   ....  #####
```

**Mostrar:** saída real da opção 6 com o CambridgeWords.

---

## Slide 9 — "Você quis dizer...?" (`palavrasParecidas`)

- Quando nenhuma palavra começa com o prefixo (ex.: `computr`), sugerimos palavras com
  **até 2 letras de diferença** (distância de edição de Levenshtein)
- Na Trie, a tabela da programação dinâmica é calculada **uma linha por nó**: palavras com o
  mesmo prefixo **reaproveitam** as mesmas linhas
- **Poda:** se todos os valores de uma linha já passam do limite, a subárvore inteira é
  descartada

**Exemplo:** `computr` → "Você quis dizer: compute, computer?"

---

## Slide 10 — Resultados

**Testes:** 53 testes automáticos das buscas, todos passando (`java -cp out TesteBusca`),
incluindo a comparação com uma versão "força bruta" em 2.000 consultas aleatórias.

**Desempenho** (`java -cp out BenchmarkBusca`, 100.000 palavras, 10 sugestões por consulta,
melhor de 4 execuções):

| Auto-complete | tempo por consulta |
|---|---|
| Lista comum (varre tudo) | ~3.200 µs |
| **Trie** | **~2–3 µs** (~1.000× mais rápida) |
| Vetor ordenado + busca binária | ~0,6 µs |

| Inserir mantendo a ordem | tempo por palavra |
|---|---|
| **Trie** | **~1,5–2,5 µs** |
| Vetor ordenado | ~11–20 µs (cresce com n) |

**Conclusão honesta:** só para listar sugestões, um vetor ordenado com busca binária também é
muito rápido. A Trie ganha porque faz **tudo** bem ao mesmo tempo: insere e remove em O(L),
acha o maior prefixo numa descida e permite a busca de palavras parecidas com poda.

> Antes da apresentação, rodar `java -cp out BenchmarkBusca` com o
> `data/CambridgeWords.txt` e atualizar os números (o programa usa o arquivo
> automaticamente quando ele existe).

---

## Na demonstração (opções do João)

1. Opção **1**: prefixo `car`, Enter, Enter → 10 sugestões em ordem alfabética
2. Opção **1**: prefixo `car`, `5`, `2` → 5 sugestões, mais curtas primeiro
3. Opção **1**: prefixo `computr` → "Você quis dizer: ...?"
4. Opção **5**: texto `programmingx` → `programming`
5. Opção **6**: prefixo `ca` → total, porcentagem e próximas letras
