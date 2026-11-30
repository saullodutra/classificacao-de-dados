#!/usr/bin/env bash
# Experimento do TP2 exatamente como foi executado para o artigo.
# Grava cada tempo individual em resultados/tempos.csv e a memoria em resultados/memoria.csv.
#
# Uso:  ./roda_experimento.sh        (Linux / macOS / WSL / Git Bash)
# Requer: JDK 17+.  Tempo aproximado na maquina do artigo: ~15 minutos.
set -e
cd "$(dirname "$0")"
mkdir -p bin resultados
javac -d bin src/*.java
java -Xmx2g -cp bin Experimento --reps 30 --aquec 5 --pasta grafos --saida resultados --seed 2026 \
  | tee resultados/log_experimento.txt
