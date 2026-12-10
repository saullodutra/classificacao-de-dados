"""Converte a lista alfabética do CambridgeWords (PDF -> texto com layout) em
um arquivo 'palavra;classe' por linha, que o WordLoader do TP3 lê."""
import re
import sys

POS = {"n", "v", "adj", "adv", "prep", "conj", "det", "pron", "exclam", "mv",
       "av", "phr", "phrv", "pi", "pl", "abbrev", "sing", "ad", "pon"}
GRUPO = re.compile(r"\(([^()]*)\)")
PALAVRA_VALIDA = re.compile(r"[a-z]+([ '\-][a-z]+)*")
# entradas que o layout do PDF deixou presas dentro de exemplos ou sem classe
EXTRAS = [("poor", "adj"), ("slow", "adj"), ("wear", "v"), ("garden", "n"),
          ("jogging", "n"), ("film star", "n"), ("truck", "n"),
          ("well made", "adv & adj"), ("well-made", "adv & adj"), ("in half", "prep phr")]

# pedaços de exemplos que o layout do PDF juntou com uma classe gramatical
REMOVER = {"a straight road", "during my exams", "ingredients in half", "you've been late",
           "going out", "in australia", "the same", "year's model"}


def eh_classe(conteudo):
    tokens = re.split(r"[\s,&]+", conteudo.strip())
    tokens = [t for t in tokens if t]
    return bool(tokens) and all(t in POS for t in tokens)


def expandir(texto):
    """'grand(d)ad' -> grandad, granddad ; 'ad (advertisement)' -> ad"""
    texto = re.sub(r"\s+\([^()]*\)", " ", texto)          # parênteses separados: remove
    m = re.search(r"([A-Za-z])\(([^()]*)\)", texto)       # parênteses colados: duas formas
    if m:
        sem = texto[:m.start() + 1] + texto[m.end():]
        com = texto[:m.start() + 1] + m.group(2) + texto[m.end():]
        return expandir(sem) + expandir(com)
    return [texto]


def palavras_da_celula(celula):
    resultado = []
    inicio = 0
    for g in GRUPO.finditer(celula):
        if not eh_classe(g.group(1)):
            continue
        texto = celula[inicio:g.start()]
        classe = re.sub(r"\s+", " ", g.group(1).strip()).replace("phrv", "phr v").replace(" pi", " pl")
        inicio = g.end()
        texto = re.sub(r"\s+I\s+", "/", texto)            # OCR: 'I' no lugar de '/'
        for forma in expandir(texto):
            for parte in forma.split("/"):
                p = re.sub(r"\s+", " ", parte).strip().strip("!?.").lower()
                if PALAVRA_VALIDA.fullmatch(p):
                    resultado.append((p, classe))
    return resultado


def main(entrada, saida):
    vistas = {}
    for linha in open(entrada, encoding="utf-8"):
        linha = re.sub(r"•\s+", "• ", linha)              # mantém o marcador junto do exemplo
        for celula in re.split(r"\s{2,}", linha.strip()):
            if not celula or celula.startswith("•"):
                continue
            for palavra, classe in palavras_da_celula(celula):
                vistas.setdefault(palavra, classe)
    for palavra in REMOVER:
        vistas.pop(palavra, None)
    for palavra, classe in EXTRAS:
        vistas.setdefault(palavra, classe)
    with open(saida, "w", encoding="utf-8", newline="\n") as f:
        for palavra in sorted(vistas):
            f.write(f"{palavra};{vistas[palavra]}\n")
    print(len(vistas), "palavras")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
