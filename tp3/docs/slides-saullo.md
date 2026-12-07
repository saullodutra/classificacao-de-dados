# Conteúdo dos slides — parte do Saullo

Roteiro dos slides sobre a estrutura da Trie. Juntar com os slides do João na quarta (09/12).

---

## Slide 1 — Como a Trie é organizada

- Cada **nó** representa uma letra
- Cada **caminho** da raiz até um nó marcado forma uma palavra
- Palavras com o mesmo começo **compartilham** o caminho

**Desenho:** Trie com `car`, `card`, `care`, `cat`

```
        (raiz)
          |
          c
          |
          a
         / \
        r   t  <- "cat"
       / \
      d   e
```
(marcar `car`, `card`, `care` e `cat` como fim de palavra)

**Fala:** "Em vez de guardar cada palavra inteira separada, a Trie reaproveita o começo. As quatro palavras usam o mesmo 'c' e o mesmo 'a'."

---

## Slide 2 — O nó (`TrieNode`)

- `filhos`: mapa letra → próximo nó (TreeMap, já fica em ordem alfabética)
- `fimDePalavra`: indica se uma palavra termina ali

**Fala:** "O TreeMap mantém as letras ordenadas, então as sugestões já saem em ordem alfabética, sem precisar ordenar depois."

---

## Slide 3 — Inserção (`insert`)

1. Começa na raiz
2. Para cada letra: se o filho existe, desce; se não, cria
3. No último nó, marca `fimDePalavra = true`

**Exemplo animado:** inserir `card` numa Trie que já tem `car` → só cria o nó `d`.

**Custo:** O(L), L = tamanho da palavra

---

## Slide 4 — Busca exata (`contains`)

- Desce pelas letras; se faltar um nó, a palavra não existe
- Chegou no fim? Só existe se o nó estiver **marcado**

**Pegadinha:** com apenas `card` inserida, `car` tem caminho, mas **não é palavra**.

---

## Slide 5 — Remoção (`delete`)

1. Desce até o último nó e desmarca `fimDePalavra`
2. Na volta (recursão), apaga os nós que ficaram **sem filhos e sem marcação**

**Exemplos:**
- Remover `card` (com `car` e `care`): apaga só o `d`
- Remover `car` (com `card`): só desmarca o `r`, nada é apagado

**Fala:** "O cuidado da remoção é não apagar um nó que outra palavra ainda usa."

---

## Slide 6 — Carregando o CambridgeWords (`WordLoader`)

Para cada linha do arquivo:
1. **Extrai** a palavra (primeira coluna)
2. **Normaliza** (minúsculas, sem espaços sobrando)
3. **Valida** (descarta vazias e caracteres inválidos)
4. **Insere** na Trie

**Mostrar:** saída real do carregamento (linhas lidas, palavras inseridas, repetidas, ignoradas e tempo em ms).

---

## Slide 7 — Testes da estrutura

- 33 testes automáticos, todos passando (`java -cp out TesteEstrutura`)
- Casos testados: palavra repetida, prefixo que não é palavra, remoção que não pode apagar outras palavras, entradas vazias, arquivo com maiúsculas, colunas e caracteres inválidos

**Mostrar:** print do terminal com `Resultado: 33 passaram, 0 falharam.`

---

## Na demonstração (opções do Saullo)

1. Opção **2**: verificar `computer` (existe) e `computr` (não existe)
2. Opção **3**: adicionar uma palavra nova (ex.: `unipampa`) e verificar com a opção 2
3. Opção **4**: remover `unipampa` e verificar de novo
