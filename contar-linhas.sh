#!/usr/bin/env bash
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

classify() {
  case "${1##*/}" in
    package-lock.json|pnpm-lock.yaml|yarn.lock|next-env.d.ts|mvnw|mvnw.cmd) return 1 ;;
    application*.yml|application*.yaml|application*.properties)            echo "Config" ;;
    Dockerfile*|*.Dockerfile|*.dockerfile|*.yml|*.yaml|.dockerignore)      echo "Docker" ;;
    *.ts|*.tsx)                                  echo "TypeScript/TSX" ;;
    *.js|*.jsx|*.mjs)                            echo "JavaScript" ;;
    *.css|*.scss)                                echo "CSS" ;;
    *.java)                                      echo "Java" ;;
    *.sql)                                       echo "SQL" ;;
    *.xml|*.json)                                echo "Config" ;;
    *) return 1 ;;
  esac
}

git ls-files --cached --others --exclude-standard -z |
while IFS= read -r -d '' f; do
  [ -f "$f" ] || continue
  type=$(classify "$f") || continue
  total=$(wc -l < "$f")
  nonblank=$(grep -c '[^[:space:]]' "$f" || true)
  printf '%s\t%s\t%s\n' "$type" "$total" "$nonblank"
done |
awk -F'\t' '
  { files[$1]++; lines[$1]+=$2; code[$1]+=$3; tf++; tl+=$2; tc+=$3 }
  END {
    fmt = "%-16s %9s %10s %10s %9s\n"
    printf fmt, "Tipo", "Arquivos", "Total", "Com texto", "Vazias"
    printf fmt, "----------------", "---------", "----------", "----------", "---------"
    fflush()
    cmd = "sort -k3 -nr"
    for (t in files) printf "%-16s %9d %10d %10d %9d\n", t, files[t], lines[t], code[t], lines[t]-code[t] | cmd
    close(cmd)
    printf fmt, "----------------", "---------", "----------", "----------", "---------"
    printf "%-16s %9d %10d %10d %9d\n", "TOTAL", tf, tl, tc, tl-tc
  }'
