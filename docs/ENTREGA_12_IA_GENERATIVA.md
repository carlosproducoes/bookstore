# Guia Técnico e Roteiro de Apresentação — Entrega 12: Chatbot de Recomendação com IA Generativa (RNF0044)

## 1. Fluxo Completo em 6 Passos (Critérios 3.b, 3.c, 3.d e 3.e)

```text
[1. MySQL -> fine_tuning_dataset.jsonl]
       ↓
[2. Google Colab (GPU T4) -> Treinamento LoRA -> bookstation-v1.gguf]
       ↓
[3. Ollama Local (macOS) -> ollama create bookstation-v1 -f ai-training/Modelfile]
       ↓
[4. Mensagem no Chat -> Busca Catálogo/Estoque Atual + Compras + Preferências + Últimas 8 Mensagens]
       ↓
[5. POST para Ollama (temperature: 0.2) | Fallback automático: Google Gemini 2.5 Flash]
       ↓
[6. Resposta na Tela + Botões (👍 Útil / 👎 Não útil) -> Alimentam o próximo .jsonl]
```

### Passo 1 — Consolidação dos Dados no `ai-training/fine_tuning_dataset.jsonl`
O serviço [TrainRecommendationModel.java](../src/main/java/br/com/fatecmogidascruzes/bookstore/chat/usecases/TrainRecommendationModel.java) consulta o MySQL e gera o arquivo `.jsonl` usando exatamente os 3 blocos estruturados no `system` prompt:
- `[REGRAS RÍGIDAS DE GUARDRAIL]`
- `[DADOS DO CLIENTE]` (`Nome`, `Preferências` da tabela `category_customer`, `Compras entregues` com status `ENTREGUE`)
- `[CATÁLOGO ATIVO]` (`Título (COD: LIVxxx) | Autor | Categoria | R$ xx.xx | Estoque: xx un | xxx págs | ISBN: ... | Sinopse: ...`)

O dataset consolidado inclui:
- `SFT_PERSONALIZED_PROFILE`: Recomendações personalizadas para cada perfil de cliente.
- `SFT_MULTI_TURN_MEMORY`: Diálogos multi-turno (`user` → `assistant` → `user` → `assistant`) ensinando memória de sessão.
- `SFT_BOOK_TECHNICAL_SPEC`: Fichas técnicas completas dos livros ativos nas 8 categorias.
- `SFT_FEEDBACK_HELPFUL` / `SFT_FEEDBACK_UNHELPFUL_ADJUSTED`: Pares reais `(pergunta do cliente -> resposta avaliada)` extraídos da tabela `chat_messages`.
- `GUARDRAIL_OUT_OF_SCOPE` & `GUARDRAIL_COLD_START` (~20% do dataset): Recusas educadas para assuntos fora de livros (receitas, clima, esportes), livros ausentes do catálogo (*Harry Potter*, *Crepúsculo*, *O Código Da Vinci*), cálculo de frete fora do checkout e atendimento a clientes novos sem histórico (*Cold Start* — Juliana Martins).

### Passo 2 — Treinamento do Modelo na GPU do Google Colab (`.gguf`)
O notebook [ai-training/Colab_FineTuning_Bookstation_GGUF.ipynb](../ai-training/Colab_FineTuning_Bookstation_GGUF.ipynb) utiliza **Unsloth + LoRA (Supervised Fine-Tuning)** sobre o arquivo `fine_tuning_dataset.jsonl` na GPU T4 gratuita do Google Colab e exporta o modelo treinado e quantizado no arquivo **`bookstation-v1.gguf`**.

### Passo 3 — Execução Local no Ollama (macOS)
Com o arquivo `bookstation-v1.gguf` baixado em `ai-training/`, o modelo é carregado no Ollama local através do [ai-training/Modelfile](../ai-training/Modelfile):
```bash
ollama create bookstation-v1 -f ai-training/Modelfile
```

### Passos 4, 5 e 6 — Conversa em Tempo Real, Memória de 8 Mensagens, Fallback Gemini 2.5 Flash e Feedback
Quando o cliente envia uma mensagem no chat ([ProcessChatMessage.java](../src/main/java/br/com/fatecmogidascruzes/bookstore/chat/usecases/ProcessChatMessage.java)):
1. Busca no MySQL o `[CATÁLOGO ATIVO]` com estoque atualizado, o bloco `[DADOS DO CLIENTE]` (preferências `category_customer`, compras `ENTREGUE` e feedbacks recentes 👍/👎) e as **últimas 8 mensagens** da `ChatSession` ativa.
2. Envia o payload JSON (`temperature: 0.2`) para `http://host.docker.internal:11434/api/chat` (Ollama `bookstation-v1`).
3. Caso o Ollama falhe ou esteja offline, o bloco `try/catch` aciona automaticamente o **Google Gemini 2.5 Flash** (`gemini-2.5-flash`) com o mesmo payload e histórico de 8 mensagens.
4. Exibe a resposta na tela com cards dos livros citados e os botões **`👍 Útil`** e **`👎 Não útil`**, que disparam uma nova consolidação automática do dataset a cada **5 novos feedbacks** (contadores e prévia atualizados em memória). O arquivo `ai-training/fine_tuning_dataset.jsonl` só é regravado pelo botão de consolidação do modal **`🧠 Fine-Tuning`**.

---

## 2. Base de Dados Ampliada para Testes Realistas (`database/populate/`)

- **30 Livros (`LIV001` a `LIV030`)** distribuídos em **todas as 8 categorias** (*Ficção Científica, Fantasia, Terror, Biografia, Tecnologia, Desenvolvimento Pessoal, História e Romance*), com preços variados (`R$ 21,00` a `R$ 86,40`), estoques variados (`14` a `50` unidades) e sinopses detalhadas.
- **8 Clientes (`CLI001` a `CLI008`)** com perfis distintos, incluindo a cliente **Juliana Martins (`CLI008`)** sem compras e sem preferências iniciais para demonstração de **Cold Start**.
- **28 Pedidos**, **14 Avaliações em `book_reviews`** e **14 Mensagens históricas de chat com feedbacks (`HELPFUL` / `UNHELPFUL`)** registradas.
