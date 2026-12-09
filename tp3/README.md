# TP3 — Auto-complete com Trie

Trabalho Prático 3 da disciplina **Algoritmos e Classificação de Dados (ACD)** — Engenharia de Computação, UNIPAMPA campus Bagé.

**Dupla:** Saullo e João Vitor Munhoz

## Situação

| Parte | Responsável | Situação |
|---|---|---|
| `TrieNode` e estrutura da Trie (`insert`, `contains`, `delete`, `size`) | Saullo | Concluído |
| `WordLoader` (leitura do CambridgeWords) | Saullo | Concluído |
| Menu: verificar, adicionar e remover palavra (opções 2, 3 e 4) | Saullo | Concluído |
| Testes da estrutura (`TesteEstrutura`, 33 testes) | Saullo | Concluído |
| Buscas na Trie (`keysWithPrefix`, `longestPrefixOf`, `countWithPrefix`) | João Vitor | A fazer |
| Sugestões: limite, ordenação e palavras parecidas | João Vitor | A fazer |
| Menu: auto-complete, maior prefixo e estatísticas (opções 1, 5 e 6) | João Vitor | A fazer |
| Testes das buscas | João Vitor | A fazer |
| Slides e apresentação (10/12) | Os dois | Em andamento |

## O que é

Uma aplicação de terminal que sugere palavras em inglês a partir do começo digitado (prefixo), como o teclado do celular ou a barra de busca do Google. As palavras vêm do arquivo **CambridgeWords** e ficam guardadas numa **Trie** (árvore de prefixos).

### Por que Trie?

Na Trie, palavras com o mesmo começo compartilham o mesmo caminho na árvore:

```
        (raiz)
          |
          c
          |
          a
          |
          r  <- "car"
         / \
        d   e
        ^   ^
     "card" "care"
```

Para achar as sugestões de `"car"`, basta descer 3 nós e listar o que está abaixo. Não é preciso comparar o prefixo com todas as palavras do dicionário, como numa lista comum. Inserir, buscar e remover custam **O(L)**, onde L é o tamanho da palavra, independente de quantas palavras existem.

## Funcionalidades

| Opção | O que faz |
|---|---|
| 1 | Auto-complete: lista as palavras que começam com o prefixo |
| 2 | Verifica se uma palavra existe no dicionário |
| 3 | Adiciona uma palavra nova |
| 4 | Remove uma palavra |
| 5 | Mostra a maior palavra válida que é início de um texto |
| 6 | Conta quantas palavras começam com um prefixo |

## Estrutura do projeto

```
src/
  trie/
    TrieNode.java     nó da Trie (filhos + marcação de fim de palavra)
    Trie.java         a estrutura: insert, contains, delete, size e buscas por prefixo
  app/
    WordLoader.java   lê o CambridgeWords e carrega na Trie
    App.java          menu no terminal
test/
  TesteEstrutura.java testes de insert, contains, delete, size e WordLoader
data/
  CambridgeWords.txt  base de palavras
docs/                 slides e material da apresentação
```

## Como trabalhamos no Git

- `feature/estrutura` (Saullo): estrutura da Trie, `WordLoader`, menu e testes — já na `main`
- `feature/busca` (João Vitor): buscas por prefixo e sugestões
- Tudo entra na `main` por Pull Request

## Como compilar e rodar

Precisa do **Java 17 ou mais novo** (`java -version` para conferir).

Na pasta raiz do projeto:

```bash
# compilar
javac -encoding UTF-8 -d out src/trie/*.java src/app/*.java test/*.java

# rodar a aplicação (usa data/CambridgeWords.txt)
java -cp out app.App

# rodar com outro arquivo de palavras
java -cp out app.App caminho/para/arquivo.txt

# rodar os testes
java -cp out TesteEstrutura
```

**No Windows**, se os acentos aparecerem estranhos no terminal, rode `chcp 65001` antes do `java`.

## Formato do arquivo de palavras

O `WordLoader` aceita:
- uma palavra por linha; ou
- colunas separadas por TAB, `;` ou `,` (usa a primeira coluna).

Cada palavra é convertida para minúsculas. Linhas vazias, repetidas ou com caracteres que não são letras são ignoradas (hífen, apóstrofo e espaço no meio são aceitos, como em `well-known`, `don't` e `ice cream`).

## Exemplos de uso

_(prints do terminal a adicionar)_

## Referências

- SEDGEWICK, Robert; WAYNE, Kevin. *Algorithms*. 4th Ed. Pearson, 2011. (Seção 5.2 — Tries)
