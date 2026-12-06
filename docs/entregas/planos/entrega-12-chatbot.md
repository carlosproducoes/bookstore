# Entrega 12 — Chatbot de recomendação com IA generativa (23/11/2026)

- **Tipo:** apresentação presencial, com teste ao vivo pelo professor
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 12
- **Plano escrito em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

Integração com IA generativa (com justificativa da escolha), recomendação personalizada por histórico e preferências, chat para busca, dúvidas e sugestões, avaliação de cada resposta (útil ou não útil), treinamento ou ajuste fino com vendas e feedback, e os 8 itens do roteiro. Não pede PPT.

## a) O que já existe

| Exigência | Evidência | Situação |
|---|---|---|
| Integração | `chat/usecases/ProcessChatMessage.java`: Ollama (`bookstation-v1`) e Gemini 2.5 Flash como alternativa | Implementado |
| Personalização | Prompt com dados do cliente, compras ENTREGUE e preferências (`category_customer`) | Implementado |
| Feedback | `EvaluateChatMessage`, botões no chat, tabela `chat_messages` | Implementado |
| Ajuste fino | `TrainRecommendationModel` gera `ai-training/fine_tuning_dataset.jsonl`; notebook do Colab; `ai-training/Modelfile` | Implementado, com o treino feito fora do sistema (Colab) |
| Documentação | `docs/ENTREGA_12_IA_GENERATIVA.md` | Existe |
| 8 cenários | `tests/entrega-12-chatbot-recomendacao/cenario-01` a `cenario-08` | Existem |

## b) Incompleto — o que foi apurado

Foram duas execuções em 05/12/2026 (Chrome headless). Todas as respostas vieram do modelo local: a `GEMINI_API_KEY` está vazia no `.env`, então não há alternativa quando o Ollama falha.

| Cenário | 1ª execução (banco em uso por outros testes) | 2ª execução (logo após `make db:reset`, nada mais rodando) |
|---|---|---|
| 01, 06, 07 | Passaram | Passaram |
| 03 | Falhou | Passou |
| 02, 04, 08 | Falharam | Falharam, com as mesmas respostas |
| 05 | Falhou | Falhou na asserção; ver abaixo |

### Causa de cada falha

| Cenário | Causa | Como foi apurado |
|---|---|---|
| 03 | **Ambiente.** O Ollama passou do limite de 15 s nas duas perguntas, e sem chave do Gemini o chat devolveu a mensagem de erro, sem livros. A máquina rodava outros testes ao mesmo tempo | Log da aplicação (`[AI-CHAT] ... request timed out`, 20:45:10 e 20:45:57); passou na 2ª execução |
| 05 | **O teste, não o sistema.** O chat recusou a receita de bolo ("não posso fornecer receitas... estou aqui para ajudar com informações sobre livros e leitura"). O teste só aceitava as palavras "escopo" ou "livraria" | Resposta impressa nas duas execuções. A asserção foi corrigida: aceita os termos de recusa e exige que a resposta não traga a receita |
| 02 | **Limite do modelo.** Para o cliente 1 (preferências Ficção Científica e Tecnologia), o modelo recomenda "O Hobbit", que o cliente já comprou | Mesma resposta nas duas execuções e em chamada direta ao Ollama com o prompt completo |
| 04 | **Limite do modelo.** Responde que não há livro sobre robôs, com "Eu, Robô" no catálogo enviado | Idem. Com o catálogo reduzido a 6 livros, o modelo ainda abre dizendo que não encontrou e só depois cita "Eu, Robô" |
| 08 | **Limite do modelo.** Depois do 👎 em "1984", a instrução "NÃO recomendar: 1984" vai no prompt, mas o modelo repete o livro | 2ª execução. O botão de treino só regrava o `.jsonl`; o modelo em uso no Ollama não muda sem novo ajuste fino no Colab |

### Hipóteses descartadas

- **Banco alterado:** 02, 04 e 08 falharam igual com a carga inicial.
- **Variação entre execuções:** a temperatura no `.env` é 0; as respostas se repetiram.
- **Prompt cortado pelo Ollama:** o prompt completo tem 8.363 caracteres e 3.332 tokens (29 livros com sinopse). Com `num_ctx` padrão e com 8.192, a contagem de tokens e as respostas foram idênticas. O prompt não está sendo cortado.
- **Tempo de resposta:** na execução limpa, as chamadas levaram de 1 a 7 s, abaixo do limite de 15 s.

### Conclusão

As três falhas restantes são do modelo local (Qwen2.5 de 1,5 bilhão de parâmetros): ele não segue bem as preferências, a busca por tema e a lista de livros rejeitados quando recebe o catálogo de 29 livros. Um indício: o conjunto de treino (`TrainRecommendationModel`) monta exemplos com no máximo 6 livros no contexto, e em uso o modelo recebe 29. Não há conferência no servidor: a resposta depende só do prompt (`ProcessChatMessage#buildRuntimeSystemPrompt`); o servidor apenas detecta os títulos citados para montar os cards.

Nenhuma correção pequena resolve. Caminhos possíveis, **não executados** por falta de tempo antes da entrega:

1. Tirar do catálogo enviado ao modelo os livros que o cliente rejeitou (👎) e os que já comprou (resolveria 08 e parte do 02).
2. Reduzir o catálogo enviado aos livros das categorias preferidas e aos que casam com palavras da pergunta (ataca 02 e 04).
3. Preencher `GEMINI_API_KEY` e usar o Gemini como motor principal: não testado aqui, porque não há chave no `.env`.

Para o vídeo: os cenários 02, 04 e 08 falham. O enunciado final manda não esconder: mostrar a falha e explicar a causa (limite do modelo local pequeno). No bloco manual do chat, ensaiar antes os pedidos fora de contexto; a recusa da receita de bolo funcionou nas duas execuções.

Outro ponto: o arquivo `.gguf` do modelo (940 MB) não está no repositório; o `README.md` explica como obter e deixa um `[PENDENTE]` para o link.

## c) Não implementado

Nada exigido por esta entrega.

## Pendências que dependem de você

- Decidir se algum dos três caminhos acima será feito depois da entrega.
- Link para baixar o `.gguf`, ou a decisão de entregar só com o Gemini.
- Depois de rodar os cenários do chatbot, `make db:reset` antes de gravar: eles alteram os dados do chat e o cenário 08 regrava `ai-training/fine_tuning_dataset.jsonl`.
