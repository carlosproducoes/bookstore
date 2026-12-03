#!/usr/bin/env bash
# Verificação do padrão de interface (docs/UI_GUIDELINES.md). Uso: make ui-check
# Falha (exit 1) quando algum template ou script foge das regras.
set -u
cd "$(dirname "$0")/.."

T=src/main/resources/templates
JS=src/main/resources/static/js
fail=0

report() { # $1 = título, $2 = ocorrências
    if [ -n "$2" ]; then
        fail=1
        echo "❌ $1"
        echo "$2" | sed 's/^/   /'
        echo
    else
        echo "✅ $1"
    fi
}

pages=$(find "$T" -name '*.html' -not -path "$T/fragments/*" | sort)

report "Toda página usa fragments/layout :: head(título)" \
    "$(for f in $pages; do grep -q "fragments/layout :: head" "$f" || echo "$f"; done)"

report "Toda página usa fragments/layout :: header (cabeçalho próprio ou simulation-header é proibido)" \
    "$(for f in $pages; do [ "$f" = "$T/error.html" ] && continue; grep -q "fragments/layout :: header" "$f" || echo "$f"; done)"

report "Nenhum <header> escrito à mão fora dos fragmentos" \
    "$(grep -rn '<header' $pages | grep -v 'fragments/layout :: header' | grep -v "^$T/error.html:")"

report "Nenhum recurso externo (http/https) em src/href — tudo local para apresentar sem internet" \
    "$(grep -rnE '(src|href)="https?://' "$T" "$JS")"

report "Nenhum confirm()/alert()/prompt() nativo (use data-confirm e App.notify)" \
    "$(grep -rnE '(^|[^A-Za-z_.$])(confirm|alert|prompt)\([^)]' "$T" "$JS" | grep -v ':: alert(' | grep -v 'App\.')"

report "Nenhum código de requisito (RF/RN/RNF) no texto das telas" \
    "$(grep -rnE '\bR(F|N|NF)[0-9]{4}\b' "$T" | grep -v '<!--')"

report "Nenhuma capa por URL de imagem (use fragments/ui :: bookCover)" \
    "$(grep -rn 'placehold\.co\|<img[^>]*capa\|<img[^>]*cover' "$T")"

report "Nenhum formatDecimal repetido (use \${@fmt.brl(valor)})" \
    "$(grep -rn '#numbers.formatDecimal' "$T")"

report "Nenhum texto menor que 12px (use text-xs ou maior)" \
    "$(grep -rnE 'text-\[(10|11)px\]' "$T" "$JS")"

echo
if [ "$fail" -ne 0 ]; then
    echo "Padrão de interface: há pendências (ver docs/UI_GUIDELINES.md)."
    exit 1
fi
echo "Padrão de interface: tudo certo."
