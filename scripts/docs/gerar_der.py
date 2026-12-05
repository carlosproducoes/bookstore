"""
docs/DATABASE.dbml -> docs/entregas/fontes/diagramas/der.puml (diagrama entidade-relacionamento).

Uso: python scripts/docs/gerar_der.py        (chamado por `make docs` antes do PlantUML)

Cada tabela mostra a chave primária e as chaves estrangeiras; as demais colunas viram
"+ N colunas", para o diagrama das 30 tabelas caber em uma página. O dicionário completo
é o próprio DATABASE.dbml.
"""
import re
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
DBML = RAIZ / "docs" / "DATABASE.dbml"
SAIDA = RAIZ / "docs" / "entregas" / "fontes" / "diagramas" / "der.puml"

# Agrupamento visual por módulo do sistema (tabela fora da lista cai em "Outros").
GRUPOS = {
    "Clientes": ["customers", "customer_telephones", "customer_addresses", "customer_credit_cards", "card_brands",
                 "category_customer"],
    "Catálogo e estoque": ["books", "authors", "publishers", "categories", "book_category", "pricing_groups",
                           "status_categories", "inventory_entries", "suppliers", "book_reviews"],
    "Carrinho e cupons": ["carts", "cart_items", "promotional_coupons", "exchange_coupons", "system_parameters"],
    "Vendas e trocas": ["orders", "order_items", "order_payments", "exchanges", "exchange_items"],
    "Chat de recomendação": ["chat_sessions", "chat_messages"],
    "Auditoria e acesso": ["users", "audit_logs"],
}


def ler():
    texto = DBML.read_text(encoding="utf-8")
    tabelas = {}
    for nome, corpo in re.findall(r"^Table (\w+) \{\n(.*?)^\}", texto, flags=re.S | re.M):
        colunas = []
        for linha in corpo.splitlines():
            achado = re.match(r"\s+(\w+)\s+([\w()]+)(?:\s+\[(.*)\])?", linha)
            if achado and not linha.strip().startswith(("Note", "indexes", "//")):
                colunas.append((achado.group(1), achado.group(2), "pk" in (achado.group(3) or "").split(",")[0]))
        tabelas[nome] = colunas
    refs = re.findall(r"^Ref \w+: (\w+)\.(\w+) > (\w+)\.(\w+)", texto, flags=re.M)
    return tabelas, refs


def gerar():
    tabelas, refs = ler()
    estrangeiras = {(t, c) for t, c, _, _ in refs}
    linhas = ["@startuml der", "!include _tema.puml", "title Modelo de dados (chaves primárias e estrangeiras)",
              "left to right direction", "skinparam nodesep 25", "skinparam ranksep 45", ""]
    agrupadas = {t for nomes in GRUPOS.values() for t in nomes}
    grupos = dict(GRUPOS)
    grupos["Outros"] = [t for t in tabelas if t not in agrupadas]
    for grupo, nomes in grupos.items():
        nomes = [n for n in nomes if n in tabelas]
        if not nomes:
            continue
        linhas.append(f'package "{grupo}" {{')
        for nome in nomes:
            colunas = tabelas[nome]
            linhas.append(f"  entity {nome} {{")
            for coluna, tipo, pk in colunas:
                if pk:
                    linhas.append(f"    * **{coluna}** : {tipo} <<PK>>")
            linhas.append("    --")
            demais = 0
            for coluna, tipo, pk in colunas:
                if pk:
                    continue
                if (nome, coluna) in estrangeiras:
                    linhas.append(f"    {coluna} : {tipo} <<FK>>")
                else:
                    demais += 1
            if demais:
                linhas.append(f"    //+ {demais} colunas//")
            linhas.append("  }")
        linhas.append("}")
        linhas.append("")
    for tabela, coluna, alvo, _ in refs:
        linhas.append(f"{alvo} ||--o{{ {tabela}")
    linhas += ["@enduml", ""]
    SAIDA.write_text("\n".join(linhas), encoding="utf-8")
    return len(tabelas), len(refs)


if __name__ == "__main__":
    total, relacoes = gerar()
    print(f"✅ {SAIDA.relative_to(RAIZ)} ({total} tabelas, {relacoes} relacionamentos)")
