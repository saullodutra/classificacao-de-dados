"""
Gera relatorio/tabelas-saullo/tab_replicacao.tex: razão MA/LA das medianas e resultado do teste
do Fator A nas duas máquinas, lado a lado. Rode antes os dois:
  python3 analise/analise.py
  python3 analise/analise.py saullo
e depois:
  python3 analise/compara_maquinas.py
"""
from pathlib import Path
import pandas as pd

RAIZ = Path(__file__).resolve().parent.parent
tj = pd.read_csv(RAIZ / "analise" / "saida" / "testes_hipoteses.csv")
ts = pd.read_csv(RAIZ / "analise" / "saida-saullo" / "testes_hipoteses.csv")


def v(x, c=2):
    return f"{x:.{c}f}".replace(".", ",")


out = [r"\begin{tabular}{llr rc rc}", r"\toprule",
       r" & & & \multicolumn{2}{c}{Máquina 1 (João)} & \multicolumn{2}{c}{Máquina 2 (Saullo)} \\",
       r"\cmidrule(lr){4-5}\cmidrule(lr){6-7}",
       r"Algoritmo & Grafo & $|V|$ & MA/LA & Rejeita? & MA/LA & Rejeita? \\", r"\midrule"]
anterior = None
for (_, a), (_, b) in zip(tj[tj.fator == "A"].iterrows(), ts[ts.fator == "A"].iterrows()):
    assert (a.algoritmo, a.V, a.comparacao) == (b.algoritmo, b.V, b.comparacao)
    if anterior and anterior != a.algoritmo:
        out.append(r"\midrule")
    anterior = a.algoritmo
    g = r"$\mathcal{E}$" if a.comparacao.startswith("Ɛ") else r"$\mathcal{D}$"
    out.append(f"{a.algoritmo} & {g} & {a.V} & {v(a.razao_medianas)} & {'sim' if a.rejeita_igualdade else 'não'}"
               f" & {v(b.razao_medianas)} & {'sim' if b.rejeita_igualdade else 'não'} \\\\")
out += [r"\bottomrule", r"\end{tabular}"]
destino = RAIZ / "relatorio" / "tabelas-saullo" / "tab_replicacao.tex"
destino.parent.mkdir(parents=True, exist_ok=True)
destino.write_text("\n".join(out) + "\n", encoding="utf-8")
print("gravado", destino)
