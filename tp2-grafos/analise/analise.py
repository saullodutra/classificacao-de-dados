"""
TP2 - Análise do experimento LA x MA (Bellman-Ford e Dijkstra).

Lê resultados-joao/tempos.csv e resultados-joao/memoria.csv (gerados pelo experimento; as pastas
resultados-* só têm o que o experimento gera) e grava em analise/saida/:
  - estatisticas.csv     média, mediana, desvio, mín, máx, CV e IC 95% por configuração
  - testes_hipoteses.csv testes das hipóteses do Fator A e do Fator B
  - kruskal_wallis.csv   comparação entre as cinco densidades
e também
  - relatorio/figuras/*.pdf|png     boxplots e gráficos do artigo
  - relatorio/tabelas/*.tex         tabelas LaTeX geradas a partir dos dados

Grafo esparso (Ɛ) e denso (Ɗ): nas hipóteses, Ɛ = densidade nominal 0,2 e Ɗ = densidade
nominal 1,0 (os extremos da tabela do enunciado). As densidades intermediárias entram nos
boxplots e na análise complementar (teste de Kruskal-Wallis entre as cinco densidades).

Uso (a partir da pasta tp2-grafos):
  python3 analise/analise.py                 analisa resultados-joao/ (máquina 1, usada no artigo)
  python3 analise/analise.py saullo          analisa resultados-saullo/ e grava em analise/saida-saullo/,
                                             relatorio/figuras-saullo/ e relatorio/tabelas-saullo/,
                                             sem mexer na análise principal
"""
from pathlib import Path
import numpy as np
import pandas as pd
from scipy import stats
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import locale
try:
    locale.setlocale(locale.LC_NUMERIC, "pt_BR.UTF-8")  # vírgula decimal nos eixos, se existir
except locale.Error:
    pass

RAIZ = Path(__file__).resolve().parent.parent
import sys
SUF = "-" + sys.argv[1] if len(sys.argv) > 1 else ""
RES = RAIZ / ("resultados" + (SUF or "-joao"))
SAIDA = RAIZ / "analise" / ("saida" + SUF)
SAIDA.mkdir(parents=True, exist_ok=True)
FIG = RAIZ / "relatorio" / ("figuras" + SUF)
TAB = RAIZ / "relatorio" / ("tabelas" + SUF)
FIG.mkdir(parents=True, exist_ok=True)
TAB.mkdir(parents=True, exist_ok=True)

ALFA = 0.05
ESPARSO, DENSO = 0.2, 1.0
ALGS = ["Bellman-Ford", "Dijkstra"]
REPRS = ["LA", "MA"]
COR = {"LA": "#2a78d6", "MA": "#eb6834"}
TXT2 = "#52514e"

plt.rcParams.update({
    "font.size": 9, "axes.titlesize": 9.5, "axes.labelsize": 9,
    "axes.edgecolor": "#c9c8c3", "axes.labelcolor": TXT2, "xtick.color": TXT2, "ytick.color": TXT2,
    "axes.grid": True, "grid.color": "#ecebe7", "grid.linewidth": 0.6, "axes.axisbelow": True,
    "axes.spines.top": False, "axes.spines.right": False,
    "legend.frameon": False, "legend.fontsize": 8,
    "axes.formatter.use_locale": True, "savefig.bbox": "tight", "figure.dpi": 150, "font.family": "DejaVu Sans",
})


def salvar(fig, nome):
    fig.savefig(FIG / f"{nome}.pdf")
    fig.savefig(FIG / f"{nome}.png", dpi=170)
    plt.close(fig)


def virgula(x, casas=2):
    return f"{x:,.{casas}f}".replace(",", "X").replace(".", ",").replace("X", ".")


def fmt_p(p):
    if p < 1e-4:
        return "$<10^{-4}$"
    return virgula(p, 4)


d = pd.read_csv(RES / "tempos.csv")
d["ms"] = d.tempo_ns / 1e6
mem = pd.read_csv(RES / "memoria.csv")
VS = sorted(d.V.unique())
DENS = sorted(d.dens_nominal.unique())

# ----------------------------------------------------------------------
# Estatísticas descritivas
# ----------------------------------------------------------------------
chave = ["algoritmo", "V", "dens_nominal", "dens_real", "E_real", "repr"]
g = d.groupby(chave).ms
est = g.agg(n="count", media="mean", mediana="median", desvio="std", minimo="min", maximo="max").reset_index()
est["cv_pct"] = 100 * est.desvio / est.media
tcrit = stats.t.ppf(0.975, est.n - 1)
est["ic95"] = tcrit * est.desvio / np.sqrt(est.n)
est.to_csv(SAIDA / "estatisticas.csv", index=False, float_format="%.6f")

# ----------------------------------------------------------------------
# Boxplots: um painel por |V|, densidade no eixo x, LA e MA lado a lado
# ----------------------------------------------------------------------
for alg in ALGS:
    fig, axs = plt.subplots(1, len(VS), figsize=(10.5, 3.3))
    for ax, v in zip(axs, VS):
        dados, pos, cores = [], [], []
        for i, dn in enumerate(DENS):
            for j, r in enumerate(REPRS):
                s = d[(d.algoritmo == alg) & (d.V == v) & (d.dens_nominal == dn) & (d.repr == r)].ms
                dados.append(s.values)
                pos.append(i + (j - 0.5) * 0.36)
                cores.append(COR[r])
        bp = ax.boxplot(dados, positions=pos, widths=0.3, patch_artist=True, showfliers=True,
                        medianprops=dict(color="#0b0b0b", linewidth=1.1),
                        flierprops=dict(marker="o", markersize=2.5, markerfacecolor="none",
                                        markeredgecolor=TXT2, alpha=0.7),
                        whiskerprops=dict(color=TXT2), capprops=dict(color=TXT2))
        for patch, c in zip(bp["boxes"], cores):
            patch.set_facecolor(c)
            patch.set_alpha(0.75)
            patch.set_edgecolor(c)
        ax.set_xticks(range(len(DENS)))
        ax.set_xticklabels([virgula(x, 1) for x in DENS])
        ax.set_xlabel("densidade nominal D")
        ax.set_title(f"|V| = {v}")
        if v == VS[0]:
            ax.set_ylabel("tempo de execução (ms)")
    handles = [plt.Rectangle((0, 0), 1, 1, color=COR[r], alpha=0.75) for r in REPRS]
    fig.legend(handles, ["Lista de adjacência (LA)", "Matriz de adjacência (MA)"],
               loc="upper center", ncol=2, bbox_to_anchor=(0.5, 1.06))
    fig.tight_layout()
    salvar(fig, "fig_box_" + ("bf" if alg == "Bellman-Ford" else "dij"))

# Boxplots só das células das hipóteses (Ɛ = 0,2 e Ɗ = 1,0), escala log, os dois algoritmos
fig, axs = plt.subplots(1, 2, figsize=(10.5, 3.4), sharey=False)
for ax, alg in zip(axs, ALGS):
    dados, pos, cores, rot = [], [], [], []
    k = 0
    for v in VS:
        for dn, nome in [(ESPARSO, "Ɛ"), (DENSO, "Ɗ")]:
            for j, r in enumerate(REPRS):
                s = d[(d.algoritmo == alg) & (d.V == v) & (d.dens_nominal == dn) & (d.repr == r)].ms
                dados.append(s.values)
                pos.append(k + (j - 0.5) * 0.36)
                cores.append(COR[r])
            rot.append(f"{nome}\n|V|={v}")
            k += 1
    bp = ax.boxplot(dados, positions=pos, widths=0.3, patch_artist=True,
                    medianprops=dict(color="#0b0b0b", linewidth=1.1),
                    flierprops=dict(marker="o", markersize=2.5, markerfacecolor="none", markeredgecolor=TXT2))
    for patch, c in zip(bp["boxes"], cores):
        patch.set_facecolor(c)
        patch.set_alpha(0.75)
        patch.set_edgecolor(c)
    ax.set_yscale("log")
    ax.set_xticks(range(k))
    ax.set_xticklabels(rot)
    ax.set_title(alg)
    ax.set_ylabel("tempo (ms, escala log)")
handles = [plt.Rectangle((0, 0), 1, 1, color=COR[r], alpha=0.75) for r in REPRS]
fig.legend(handles, ["LA", "MA"], loc="upper center", ncol=2, bbox_to_anchor=(0.5, 1.05))
fig.tight_layout()
salvar(fig, "fig_box_hipoteses")

# Razão MA / LA das medianas em função da densidade real
fig, axs = plt.subplots(1, 2, figsize=(9, 3.1))
marc = {100: "o", 200: "s", 500: "^"}
CORV = {100: "#2a78d6", 200: "#eb6834", 500: "#1baf7a"}
for ax, alg in zip(axs, ALGS):
    for v in VS:
        e = est[(est.algoritmo == alg) & (est.V == v)].pivot(index="dens_real", columns="repr", values="mediana")
        ax.plot(e.index, e.MA / e.LA, marker=marc[v], color=CORV[v], label=f"|V| = {v}")
    ax.axhline(1, color=TXT2, linewidth=0.8, linestyle="--")
    ax.set_title(alg)
    ax.set_xlabel("densidade real D")
    ax.set_ylabel("mediana MA / mediana LA")
    ax.legend()
fig.tight_layout()
salvar(fig, "fig_razao")

# Memória
fig, ax = plt.subplots(figsize=(5.2, 3.2))
for v in VS:
    for r in REPRS:
        m = mem[(mem.V == v) & (mem.repr == r)].sort_values("dens_real")
        ax.plot(m.dens_real, m.bytes / 1024, marker=marc[v], color=COR[r],
                linestyle="-" if r == "LA" else "--", label=f"{r}, |V| = {v}")
ax.set_yscale("log")
ax.set_xlabel("densidade real D")
ax.set_ylabel("memória ocupada (KB, escala log)")
ax.legend(ncol=2, fontsize=7)
fig.tight_layout()
salvar(fig, "fig_memoria")

# ----------------------------------------------------------------------
# Testes de hipótese
# ----------------------------------------------------------------------
def amostra(alg, v, dn, r):
    return d[(d.algoritmo == alg) & (d.V == v) & (d.dens_nominal == dn) & (d.repr == r)].ms.values


linhas = []
for alg in ALGS:
    for v in VS:
        # Fator A: LA x MA, dentro de Ɛ e dentro de Ɗ
        for dn, tipo in [(ESPARSO, "Ɛ"), (DENSO, "Ɗ")]:
            a, b = amostra(alg, v, dn, "LA"), amostra(alg, v, dn, "MA")
            linhas.append(dict(fator="A", algoritmo=alg, V=v, comparacao=f"{tipo}: LA x MA",
                               grupo1=f"{tipo}(LA)", grupo2=f"{tipo}(MA)", a=a, b=b))
        # Fator B: Ɛ x Ɗ, dentro de LA e dentro de MA
        for r in REPRS:
            a, b = amostra(alg, v, ESPARSO, r), amostra(alg, v, DENSO, r)
            linhas.append(dict(fator="B", algoritmo=alg, V=v, comparacao=f"{r}: Ɛ x Ɗ",
                               grupo1=f"Ɛ({r})", grupo2=f"Ɗ({r})", a=a, b=b))

for l in linhas:
    a, b = l.pop("a"), l.pop("b")
    l["n1"], l["n2"] = len(a), len(b)
    l["media1_ms"], l["media2_ms"] = a.mean(), b.mean()
    l["mediana1_ms"], l["mediana2_ms"] = np.median(a), np.median(b)
    l["razao_medianas"] = np.median(b) / np.median(a)
    l["shapiro_p1"], l["shapiro_p2"] = stats.shapiro(a).pvalue, stats.shapiro(b).pvalue
    l["welch_p"] = stats.ttest_ind(a, b, equal_var=False).pvalue
    u = stats.mannwhitneyu(a, b, alternative="two-sided")
    l["mw_U"], l["mw_p"] = u.statistic, u.pvalue
    # tamanho de efeito: delta de Cliff = 2U/(n1 n2) - 1 (de -1 a 1)
    l["cliff_delta"] = 2 * u.statistic / (len(a) * len(b)) - 1

t = pd.DataFrame(linhas)
# correção de Holm-Bonferroni sobre todos os testes Mann-Whitney
ordem = np.argsort(t.mw_p.values)
m = len(t)
ajust = np.empty(m)
acum = 0
for k, i in enumerate(ordem):
    acum = max(acum, min(1, (m - k) * t.mw_p.values[i]))
    ajust[i] = acum
t["mw_p_holm"] = ajust
t["rejeita_igualdade"] = t.mw_p_holm < ALFA
t.to_csv(SAIDA / "testes_hipoteses.csv", index=False, float_format="%.6g")

# Kruskal-Wallis entre as 5 densidades (complementar)
kw = []
for alg in ALGS:
    for v in VS:
        for r in REPRS:
            grupos = [amostra(alg, v, dn, r) for dn in DENS]
            h = stats.kruskal(*grupos)
            kw.append(dict(algoritmo=alg, V=v, repr=r, H=h.statistic, p=h.pvalue))
kw = pd.DataFrame(kw)
kw.to_csv(SAIDA / "kruskal_wallis.csv", index=False, float_format="%.6g")

# ----------------------------------------------------------------------
# Tabelas LaTeX
# ----------------------------------------------------------------------
def tabela_descritiva(alg, arq):
    e = est[est.algoritmo == alg]
    out = [r"\begin{tabular}{rrrr rrr rrr}", r"\toprule",
           r" & & & & \multicolumn{3}{c}{LA (ms)} & \multicolumn{3}{c}{MA (ms)} \\",
           r"\cmidrule(lr){5-7}\cmidrule(lr){8-10}",
           r"$|V|$ & $D_{nom}$ & $D_{real}$ & $|E|$ & média & mediana & CV\% & média & mediana & CV\% \\",
           r"\midrule"]
    for v in VS:
        for dn in DENS:
            la = e[(e.V == v) & (e.dens_nominal == dn) & (e.repr == "LA")].iloc[0]
            ma = e[(e.V == v) & (e.dens_nominal == dn) & (e.repr == "MA")].iloc[0]
            casas = 3 if max(la.media, ma.media) < 10 else 2
            out.append(f"{v} & {virgula(dn, 1)} & {virgula(la.dens_real, 3)} & {virgula(la.E_real, 0)}"
                       + f" & {virgula(la.media, casas)} & {virgula(la.mediana, casas)} & {virgula(la.cv_pct, 1)}"
                       + f" & {virgula(ma.media, casas)} & {virgula(ma.mediana, casas)} & {virgula(ma.cv_pct, 1)} \\\\")
        if v != VS[-1]:
            out.append(r"\addlinespace")
    out += [r"\bottomrule", r"\end{tabular}"]
    (TAB / arq).write_text("\n".join(out) + "\n", encoding="utf-8")


tabela_descritiva("Bellman-Ford", "tab_desc_bf.tex")
tabela_descritiva("Dijkstra", "tab_desc_dij.tex")


def tabela_testes(fator, arq):
    s = t[t.fator == fator]
    out = [r"\begin{tabular}{llrrrrrc}", r"\toprule",
           r"Algoritmo & Comparação & $|V|$ & med.$_1$ (ms) & med.$_2$ (ms) & razão & $p$ (Holm) & Rejeita $\approx$? \\",
           r"\midrule"]
    for alg in ALGS:
        for _, l in s[s.algoritmo == alg].iterrows():
            comp = l.comparacao.replace(" x ", r" $\times$ ").replace("Ɛ", r"$\mathcal{E}$").replace("Ɗ", r"$\mathcal{D}$")
            casas = 3 if max(l.mediana1_ms, l.mediana2_ms) < 10 else 2
            out.append(f"{alg} & {comp} & {l.V} & {virgula(l.mediana1_ms, casas)} & {virgula(l.mediana2_ms, casas)}"
                       f" & {virgula(l.razao_medianas, 2)} & {fmt_p(l.mw_p_holm)} & {'sim' if l.rejeita_igualdade else 'não'} \\\\")
        if alg != ALGS[-1]:
            out.append(r"\midrule")
    out += [r"\bottomrule", r"\end{tabular}"]
    (TAB / arq).write_text("\n".join(out) + "\n", encoding="utf-8")


tabela_testes("A", "tab_testes_a.tex")
tabela_testes("B", "tab_testes_b.tex")

# memória
out = [r"\begin{tabular}{rrrrrr}", r"\toprule",
       r"$|V|$ & $D_{nom}$ & $|E|$ & LA (KB) & MA (KB) & MA/LA \\", r"\midrule"]
for v in VS:
    for dn in DENS:
        la = mem[(mem.V == v) & (mem.dens_nominal == dn) & (mem.repr == "LA")].iloc[0]
        ma = mem[(mem.V == v) & (mem.dens_nominal == dn) & (mem.repr == "MA")].iloc[0]
        out.append(f"{v} & {virgula(dn, 1)} & {virgula(la.E_real, 0)}"
                   + f" & {virgula(la.bytes / 1024, 0)} & {virgula(ma.bytes / 1024, 0)} & {virgula(ma.bytes / la.bytes, 2)} \\\\")
    if v != VS[-1]:
        out.append(r"\addlinespace")
out += [r"\bottomrule", r"\end{tabular}"]
(TAB / "tab_memoria.tex").write_text("\n".join(out) + "\n", encoding="utf-8")

# ----------------------------------------------------------------------
# Resumo no terminal (para escrever o artigo)
# ----------------------------------------------------------------------
pd.set_option("display.width", 200)
print(est[["algoritmo", "V", "dens_nominal", "repr", "n", "media", "mediana", "cv_pct"]].to_string(index=False))
print()
print(t[["fator", "algoritmo", "V", "comparacao", "mediana1_ms", "mediana2_ms", "razao_medianas",
         "shapiro_p1", "shapiro_p2", "welch_p", "mw_p", "mw_p_holm", "cliff_delta", "rejeita_igualdade"]].to_string(index=False))
print()
print(kw.to_string(index=False))
print()
print("Shapiro-Wilk: celulas com p < 0,05 (nao normais):",
      int(((t.shapiro_p1 < ALFA) | (t.shapiro_p2 < ALFA)).sum()), "de", len(t), "comparacoes")
