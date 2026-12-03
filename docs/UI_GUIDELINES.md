# Guia de Interface (UI/UX) — Livraria LES

Fonte única do padrão visual. Toda tela nova ou alterada segue este guia, seja escrita por pessoa ou por IA.

- **Referência viva:** `http://localhost:8080/styleguide` mostra cada componente funcionando, com o trecho para copiar.
- **Verificação:** `make ui-check` falha se um template fugir das regras abaixo.

## 1. Onde fica cada coisa

| O quê | Arquivo |
|---|---|
| `<head>`, tokens de cor, classes de componente, cabeçalho | `templates/fragments/layout.html` (`head`, `header`) |
| Componentes (alerta, badge, título, vazio, campo, resumo, simulação, capa) | `templates/fragments/ui.html` |
| Campos de endereço | `templates/fragments/address-fields.html` |
| Campos de cartão | `templates/fragments/card-fields.html` |
| Campos do cliente (dados pessoais, senha com checklist) | `templates/fragments/customer-fields.html` |
| Página de erro (400, 403, 404, 405, 500) | `templates/error.html` |
| CSS puro (fonte, foco, capas desenhadas) | `static/css/app.css` |
| JS comum (avisos, máscaras, confirmação, alternar, estados/cidades) | `static/js/app.js` |
| Formatação de valores | `core/web/ViewFormat.java` (`@fmt`) |
| Paleta e modelo das capas | `core/web/BookCoverStyle.java` (`@covers`) |
| Bibliotecas de terceiros (versão fixa, local) | `static/vendor/` |

## 2. Esqueleto obrigatório de página

```html
<!doctype html>
<html lang="pt-BR" xmlns:th="http://www.thymeleaf.org">
<head th:replace="~{fragments/layout :: head('Título da página')}"></head>
<body class="bg-slate-50 text-slate-900">
<header th:replace="~{fragments/layout :: header(active='clientes')}"></header>
<main class="page">
  <div th:replace="~{fragments/ui :: pageHeader(title='Título da página', backUrl='/admin/customers')}"></div>
  <div th:replace="~{fragments/ui :: flash}"></div>

  <section class="card"> ... </section>
</main>
<script src="/js/pagina-especifica.js"></script>  <!-- só se a página precisar -->
</body>
</html>
```

- `active` do header: `catalogo`, `carrinho`, `pedidos`, `clientes`, `admin-pedidos`, `analise`.
- O header mostra sozinho o contador do carrinho (`#nav-cart-count`, livros com reserva ativa) e o aviso de trocas autorizadas; a tela não precisa enviar nada.
- Tamanho mínimo de texto: `text-xs` (12px). `text-[10px]` e `text-[11px]` são reprovados pelo `make ui-check`.
- O título vira `Título da página · Livraria LES` na aba do navegador.

## 3. Regras

1. **Layout:** toda página usa `layout :: head`, `layout :: header` e `<main class="page">`. É proibido escrever `<header>` próprio, `<head>` próprio ou `<script src="https://...">`.
2. **Estilo:** botões, campos, alertas, badges e tabelas só pelas classes e fragmentos deste guia. Cor de ação fora de `.btn-*` é erro. Utilitários do Tailwind servem para espaçamento e grid, não para recriar um componente.
3. **Formulários:** todo campo tem `<label>` visível e espaço para o erro (`ui :: field` ou `ui :: fieldError`). Placeholder é exemplo de valor, nunca rótulo.
4. **Mensagens:** só pelos atributos `success`, `error`, `warning` e `info`, exibidos por `ui :: flash`. Não crie atributos novos como `formError`.
5. **Status:** nomes exatamente como no DRS (`EM PROCESSAMENTO`, `APROVADA`, `REPROVADA`, `EM TRANSPORTE`, `ENTREGUE`, `EM TROCA`, `TROCA AUTORIZADA`, `TROCADO`, `ATIVO`, `INATIVO`), sempre por `ui :: statusBadge`.
6. **Texto:** a tela não mostra códigos de requisito (RF/RN/RNF). A rastreabilidade fica nos testes e na documentação.
7. **Ids:** `id` em kebab-case em todo elemento acionável ou validado. Um `id` existente nunca é renomeado, porque os testes Selenium dependem dele.
8. **Valores:** `${@fmt.brl(v)}`, `${@fmt.cpf(v)}`, `${@fmt.cep(v)}`, `${@fmt.telefone(ddd, numero)}`, `${@fmt.data(d)}`, `${@fmt.dataHora(d)}`, `${@fmt.decimal(v)}` (medidas e pesos). CPF, CEP e telefone ficam no banco só com dígitos.
9. **Enums:** selects de domínio usam `${@customerOptions.xxx()}` (valor = código em inglês, texto = `.label`); para exibir, `${address.type.label}`. Nunca mostre o código.
10. **Demonstração:** ferramentas de apresentação (simular expiração, resultado da operadora, bastidores da IA) ficam só dentro de `ui :: simulacao`.
11. **Destrutivo:** excluir ou inativar usa `data-confirm="Clique de novo para ..."` (dois cliques). É proibido usar `confirm()`, `alert()` e `prompt()`.
12. **Capas:** sempre `ui :: bookCover`. Nenhuma imagem de capa nem URL externa.
13. **Offline:** nada de CDN. Uma biblioteca nova entra em `static/vendor/` com a versão no nome do arquivo.

## 4. Componentes

Todos os fragmentos de `ui.html` usam **parâmetros nomeados**; os opcionais podem ser omitidos.

| Fragmento | Uso |
|---|---|
| `ui :: flash` | `<div th:replace="~{fragments/ui :: flash}"></div>` |
| `ui :: alert(type, message, title?, id?)` | `type`: `error`, `warning`, `success` ou `info` |
| `ui :: statusBadge(status, id?)` | `<span th:replace="~{fragments/ui :: statusBadge(status=${order.status})}"></span>` |
| `ui :: pageHeader(title, subtitle?, backUrl?, backLabel?, actions?)` | ações: ver "Conteúdo dentro do fragmento" abaixo |
| `ui :: emptyState(title, text?, actionUrl?, actionLabel?, id?)` | lista vazia ou filtro sem resultado |
| `ui :: filterLink(label, url, count?, active, id?)` | filtro rápido por situação, com contagem; encode o valor com `#uris.escapeQueryParam` |
| `ui :: field(label, name, type?, required?, placeholder?, help?, mask?, maxlength?, id?)` | precisa de `th:object` no `<form>` |
| `ui :: fieldError(name)` | erro de selects, checkboxes e controles customizados |
| `ui :: summaryRow(label, value, id?, strong?, tone?)` | `value` já formatado; `strong=true` na linha de total |
| `ui :: simulacao(title, content, id?)` | bloco tracejado âmbar das ferramentas de demonstração |
| `ui :: bookCover(book, size?, muted?)` | `size`: `sm` (carrinho, chat), `md` (catálogo) ou `lg` (detalhe) |
| `address-fields :: fields(prefix?, showType?, showNotes?, idPrefix?)` | `prefix='deliveryAddress.'` para objeto aninhado |
| `card-fields :: fields(brands, isNew?, showPreferred?)` | propriedades `cardNumber`, `printedName`, `brandId`, `securityCode`, `preferred` |
| `customer-fields :: personal` | nome, gênero, nascimento, CPF, e-mail, tipo de telefone, DDD, número (cadastro e edição de cliente) |
| `customer-fields :: password(name, confirmName)` | senha + confirmação com checklist ao vivo das regras |

### Conteúdo dentro do fragmento (`actions`, `content`)

O conteúdo vai **dentro** do elemento substituído. Assim ele não aparece duas vezes:

```html
<div th:replace="~{fragments/ui :: pageHeader(title='Detalhes do cliente', actions=~{::#acoes})}">
  <div id="acoes" th:remove="tag">
    <a class="btn-secondary" th:href="@{/admin/customers/{c}/edit(c=${customer.code})}">Editar</a>
  </div>
</div>
```

### Armadilhas do Thymeleaf

- **`th:replace` roda antes de `th:if` no mesmo elemento.** Para condicionar um fragmento, envolva-o em `<th:block th:if="...">`.
- **`@bean` não é aceito em parâmetro de fragmento.** Calcule antes:
  `<div th:with="total=${@fmt.brl(t.total)}"> ... summaryRow(..., value=${total}) ... </div>`.
- **Índice de Map com variável:** use `mapa.get(chave)`. `mapa[chave]` procura a chave literal `"chave"`.
- **`T(...)` e `new` são bloqueados** em templates. Mande o valor pronto pelo controller.

## 5. Classes de componente (`layout.html`)

| Classe | Uso |
|---|---|
| `.page` | contêiner do `<main>` |
| `.card` | bloco branco com borda |
| `.btn-primary` | ação principal (uma por área) |
| `.btn-secondary` | ação secundária ou cancelar |
| `.btn-accent` | ação de destaque não destrutiva (filtros, análise) |
| `.btn-danger` | excluir ou inativar (com `data-confirm`) |
| `.label` / `.field` / `.field-invalid` / `.field-error` / `.field-help` | formulários |
| `.table` | tabela; envolva em `div.overflow-x-auto` para o celular |
| `.badge` | base do `statusBadge` |
| `.simulacao` | base do bloco de simulação |

Tokens de cor: `brand` (slate-900, ações) e `accent` (indigo-600, destaque). As paletas das capas ficam em `app.css`.

## 6. JavaScript comum (`app.js`)

Carregado em toda página pelo `layout :: head`. Não precisa incluir.

| Recurso | Como usar |
|---|---|
| Aviso flutuante | `App.notify('Endereço salvo.', 'success')` |
| Erro de `fetch` | `if (!resp.ok) await App.notifyHttpError(resp);` e, no `catch`, `App.notifyNetworkError()` |
| Máscara | `data-mask="cpf"`, `"phone"`, `"cep"` ou `"digits"` |
| Dois cliques | `<button class="btn-danger" data-confirm="Clique de novo para excluir">Excluir</button>` |
| Mostrar/ocultar | `<button data-toggle-target="filtros" aria-controls="filtros" aria-expanded="false">` |
| Estados e cidades | automático dentro de `address-fields :: fields` (dados em `/data/municipios/UF.json`) |
| Quantidade (+/−) | `<button data-qty-step="1" data-qty-target="id-do-input">+</button>`; `data-qty-submit` envia o form ao mudar; `data-qty-autosubmit` no input envia ao digitar. Respeita `min`/`max` |
| Contagem regressiva | `<span data-countdown-seconds="900" data-countdown-warn="id-do-aviso">` mostra mm:ss, revela o aviso aos 5 min e recarrega a página ao zerar |
| Regras de senha | `data-password-rules="id-da-lista"` na senha e `data-password-confirm="id-da-senha"` na confirmação (já incluso em `customer-fields :: password`) |

## 7. Erros: onde cada um aparece

| Situação | Onde | Como |
|---|---|---|
| Campo inválido | junto ao campo | `@Valid` + `ui :: field` ou `ui :: fieldError` |
| Regra de negócio violada | na mesma tela | use case lança `IllegalArgumentException`; o controller devolve em `error` (`ui :: flash`) |
| Recurso inexistente | página de erro 404 | use case lança `core.exceptions.NotFoundException` |
| Sem acesso, requisição inválida, método errado | página de erro 403, 400 ou 405 | automático (`templates/error.html`) |
| Falha inesperada | página de erro 500 | automático, com código de referência igual ao do log |
| Falha em `fetch` (AJAX) | aviso flutuante | `App.notifyHttpError` / `App.notifyNetworkError` |

Nenhuma tela monta a própria página de erro.

## 8. Checklist de tela

- [ ] `layout :: head('Título')`, `layout :: header(active=...)`, `<main class="page">`, `ui :: pageHeader`, `ui :: flash`
- [ ] Botões só com `.btn-*`; uma ação primária por área
- [ ] Todo campo com `<label>` e erro; placeholder só como exemplo
- [ ] Status por `statusBadge`; valores por `@fmt`
- [ ] Lista vazia com `emptyState`; tabela em `overflow-x-auto`
- [ ] Ação destrutiva com `data-confirm`
- [ ] Nenhum código RF/RN/RNF, nenhuma URL externa
- [ ] Ids existentes preservados; ids novos em kebab-case
- [ ] Funciona em 390 px e por teclado (Tab, Enter, Esc)
- [ ] `make ui-check` sem pendências para o arquivo alterado
- [ ] Componente novo? Adicione-o ao `ui.html`, ao `/styleguide` e a este guia
