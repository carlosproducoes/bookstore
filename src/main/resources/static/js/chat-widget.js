/*
 * Assistente literário com IA (fragments/chat-widget.html).
 *   - a pergunta aparece na hora, seguida de "digitando…" até a resposta chegar;
 *   - falha de rede/servidor aparece dentro da conversa e no aviso padrão (App.notify*);
 *   - Esc fecha o modal de ajuste fino ou o painel;
 *   - ações por data-chat="..." e data-chat-prompt (sem onclick no HTML).
 * window.LesChat continua público: os testes Selenium chamam LesChat.openPanel().
 */
window.LesChat = (function () {
    let state = null;
    let sending = false;

    const $ = id => document.getElementById(id);

    function escapeHtml(str) {
        if (str == null) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    function formatMarkdown(text) {
        let html = escapeHtml(text);
        html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>');
        html = html.replace(/\*(.+?)\*/g, '<em>$1</em>');
        html = html.replace(/`(.+?)`/g, '<code class="rounded bg-slate-200 px-1 py-0.5 text-xs font-mono">$1</code>');
        return html.replace(/\n/g, '<br>');
    }

    function brl(value) {
        return 'R$ ' + Number(value || 0).toFixed(2).replace('.', ',');
    }

    /** fetch padronizado: devolve a resposta OK ou null (o erro já foi avisado). */
    async function request(url, options) {
        try {
            const resp = await fetch(url, options);
            if (!resp.ok) {
                await App.notifyHttpError(resp);
                return null;
            }
            return resp;
        } catch (e) {
            App.notifyNetworkError();
            return null;
        }
    }

    function postJson(url, body) {
        return request(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: body === undefined ? undefined : JSON.stringify(body)
        });
    }

    async function loadState() {
        const resp = await request('/api/chat/state');
        if (!resp) return false;
        state = await resp.json();
        renderState();
        return true;
    }

    function renderState() {
        if (!state) return;
        $('chat-customer-name').textContent = state.customerName || ('Cliente #' + state.customerId);
        if (state.trainingStatus) renderTrainingStatus(state.trainingStatus);
        renderPreferences(state.categories || []);
        renderMessages(state.messages || []);
    }

    function renderPreferences(categories) {
        $('chat-preferences-bar').innerHTML = categories.map(cat => {
            const tone = cat.preferred
                ? 'border-emerald-400 bg-emerald-400 font-bold text-slate-950'
                : 'border-slate-700 bg-slate-800 text-slate-300 hover:bg-slate-700';
            return `<button type="button" id="pref-cat-${cat.id}" data-category-id="${cat.id}" data-preferred="${cat.preferred}"
                            aria-pressed="${cat.preferred}"
                            class="rounded-full border px-2 py-0.5 text-xs transition ${tone}">
                        ${cat.preferred ? '✓ ' : ''}${escapeHtml(cat.name)}
                    </button>`;
        }).join('');
    }

    function welcomeHtml() {
        const name = state ? escapeHtml(state.customerName) : '';
        return `<div class="rounded-2xl border border-slate-200 bg-white p-3 text-xs leading-relaxed text-slate-600 shadow-sm">
                    Olá${name ? ', <strong>' + name + '</strong>' : ''}! Sou o assistente literário da Livraria LES.
                    Posso recomendar livros para o seu perfil, buscar títulos no catálogo, tirar dúvidas sobre um livro e sugerir trilhas de leitura.
                </div>`;
    }

    function userMessageHtml(text, id) {
        return `<div class="chat-user-message flex justify-end" data-message-id="${id || ''}">
                    <div class="max-w-[85%] rounded-2xl bg-slate-900 px-3.5 py-2.5 text-xs leading-relaxed text-white shadow-sm">${escapeHtml(text)}</div>
                </div>`;
    }

    function bookCardHtml(b) {
        return `<div class="chat-book-card mt-2 flex items-center justify-between gap-2 rounded-xl border border-slate-200 bg-slate-50 p-2.5"
                     data-book-id="${b.id}" data-book-title="${escapeHtml(b.title)}">
                    <div class="min-w-0">
                        <p class="text-xs font-bold text-slate-900">${escapeHtml(b.title)}</p>
                        <p class="text-xs text-slate-500">${escapeHtml(b.author)} · ${(b.categories || []).map(escapeHtml).join(', ')}</p>
                        <p class="mt-0.5 text-xs font-bold tabular-nums">${brl(b.price)} <span class="font-normal text-slate-500">· ${b.stock} em estoque</span></p>
                    </div>
                    <a href="/books/${b.id}" class="shrink-0 rounded-lg bg-slate-900 px-2.5 py-1.5 text-xs font-bold text-white transition hover:bg-slate-700">Ver livro</a>
                </div>`;
    }

    function aiMessageHtml(msg) {
        const isHelpful = msg.feedback === 'HELPFUL';
        const isUnhelpful = msg.feedback === 'UNHELPFUL';
        const helpfulTone = isHelpful ? 'border-emerald-600 bg-emerald-600 text-white' : 'border-slate-300 bg-white text-slate-600 hover:border-emerald-500';
        const unhelpfulTone = isUnhelpful ? 'border-rose-600 bg-rose-600 text-white' : 'border-slate-300 bg-white text-slate-600 hover:border-rose-500';
        const status = msg.feedback
            ? `<span class="chat-feedback-status rounded-full px-2 py-0.5 text-xs font-bold ${isHelpful ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'}"
                     data-feedback="${msg.feedback}">${isHelpful ? 'Avaliada: útil' : 'Avaliada: não útil'}</span>`
            : '';

        return `<div class="chat-ai-message max-w-[94%] space-y-2 rounded-2xl border border-slate-200 bg-white p-3 shadow-sm"
                     id="chat-msg-${msg.id}" data-message-id="${msg.id}">
                    <div class="chat-ai-text text-xs leading-relaxed text-slate-800">${formatMarkdown(msg.message)}</div>
                    ${(msg.recommendedBooks || []).map(bookCardHtml).join('')}
                    <div class="flex flex-wrap items-center justify-between gap-2 border-t border-slate-100 pt-2">
                        <span class="chat-engine-badge text-xs font-semibold text-slate-500">⚡ ${escapeHtml(msg.aiEngine || 'Ollama Fine-Tuned (bookstation-v1)')}</span>
                        <div class="flex items-center gap-1.5">
                            ${status}
                            <button type="button" id="btn-helpful-${msg.id}" data-feedback-message="${msg.id}" data-feedback-type="HELPFUL"
                                    aria-pressed="${isHelpful}"
                                    class="btn-feedback-helpful rounded-lg border px-2 py-0.5 text-xs font-bold transition ${helpfulTone}">👍 Útil</button>
                            <button type="button" id="btn-unhelpful-${msg.id}" data-feedback-message="${msg.id}" data-feedback-type="UNHELPFUL"
                                    aria-pressed="${isUnhelpful}"
                                    class="btn-feedback-unhelpful rounded-lg border px-2 py-0.5 text-xs font-bold transition ${unhelpfulTone}">👎 Não útil</button>
                        </div>
                    </div>
                </div>`;
    }

    function renderMessages(messages) {
        const container = $('chat-messages-container');
        container.innerHTML = welcomeHtml() + messages.map(msg =>
            msg.sender === 'USER' ? userMessageHtml(msg.message, msg.id) : aiMessageHtml(msg)
        ).join('');
        container.scrollTop = container.scrollHeight;
    }

    function appendToConversation(html) {
        const container = $('chat-messages-container');
        container.insertAdjacentHTML('beforeend', html);
        container.scrollTop = container.scrollHeight;
    }

    function renderTrainingStatus(ts) {
        const set = (id, text) => { const el = $(id); if (el) el.textContent = text; };
        set('chat-model-badge', ts.modelVersion);
        set('chat-floating-version', ts.modelVersion);
        set('chat-auto-retrain-counter', `Consolidação automática do .jsonl: ${ts.feedbacksSinceLastTrain}/${ts.autoRetrainThreshold} avaliações`);
        set('metric-model-version', ts.modelVersion);
        set('metric-last-trigger', `${ts.lastTriggerReason} (${ts.lastTrainedAt})`);
        set('metric-sales-count', `${ts.deliveredOrdersCount} pedidos (${ts.deliveredItemsCount} itens)`);
        set('metric-feedbacks-count', `${ts.helpfulFeedbacksCount} 👍 / ${ts.unhelpfulFeedbacksCount} 👎`);
        set('metric-auto-retrain-progress', `Gatilho automático: ${ts.feedbacksSinceLastTrain}/${ts.autoRetrainThreshold} novos`);
        set('metric-sft-examples', `${ts.totalSftExamples} linhas (${ts.sftPositiveExamplesCount}+ / ${ts.sftGuardrailExamplesCount} guardrails)`);
        if (ts.datasetPreview) set('training-dataset-preview', ts.datasetPreview.join('\n'));
    }

    async function sendMessage(text) {
        text = (text || '').trim();
        if (!text || sending) return;
        sending = true;
        const input = $('chat-input');
        const btn = $('chat-send-btn');
        input.value = '';
        btn.disabled = true;

        // Mostra a pergunta e o "digitando…" na hora; a resposta substitui tudo ao recarregar o estado
        appendToConversation(userMessageHtml(text));
        appendToConversation(`<div id="chat-typing" class="flex items-center gap-2 text-xs text-slate-500" role="status">
                                  <span class="inline-flex gap-1" aria-hidden="true">
                                      <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-slate-400"></span>
                                      <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-slate-400 [animation-delay:150ms]"></span>
                                      <span class="h-1.5 w-1.5 animate-bounce rounded-full bg-slate-400 [animation-delay:300ms]"></span>
                                  </span>
                                  Assistente digitando…
                              </div>`);

        const resp = await postJson('/api/chat/message', { message: text });
        const typing = $('chat-typing');
        if (typing) typing.remove();

        if (!resp || !(await loadState())) {
            appendToConversation(`<div class="rounded-xl border border-rose-200 bg-rose-50 px-3 py-2 text-xs font-medium text-rose-800" role="alert">
                                      Não foi possível obter a resposta. Tente enviar de novo.
                                  </div>`);
            input.value = text;
        }
        btn.disabled = false;
        sending = false;
        input.focus();
    }

    function setOpen(el, open) {
        el.classList.toggle('hidden', !open);
        el.classList.toggle('flex', open);
    }

    const api = {
        openPanel: async function () {
            setOpen($('chat-panel'), true);
            $('chat-toggle-btn').setAttribute('aria-expanded', 'true');
            await loadState();
            $('chat-input').focus();
        },
        closePanel: function () {
            setOpen($('chat-panel'), false);
            const toggle = $('chat-toggle-btn');
            toggle.setAttribute('aria-expanded', 'false');
            toggle.focus();
        },
        togglePanel: async function () {
            if ($('chat-panel').classList.contains('hidden')) await api.openPanel();
            else api.closePanel();
        },
        sendQuickPrompt: sendMessage,
        startNewSession: async function () {
            if (await postJson('/api/chat/session/new')) await loadState();
        },
        evaluateMessage: async function (messageId, feedbackType) {
            if (await postJson(`/api/chat/messages/${messageId}/feedback`, { feedback: feedbackType })) await loadState();
        },
        togglePreference: async function (categoryId) {
            if (await postJson('/api/chat/preferences/toggle', { categoryId: categoryId })) await loadState();
        },
        openTrainingModal: async function () {
            await loadState();
            setOpen($('chat-training-modal'), true);
            $('btn-close-training-modal').focus();
        },
        closeTrainingModal: function () {
            setOpen($('chat-training-modal'), false);
        },
        retrainModel: async function () {
            const btn = $('btn-retrain-model');
            const label = btn.textContent;
            btn.disabled = true;
            btn.textContent = 'Consolidando .jsonl…';
            const resp = await postJson('/api/chat/retrain');
            if (resp) {
                renderTrainingStatus(await resp.json());
                App.notify('Dataset .jsonl atualizado.', 'success');
            }
            btn.textContent = label;
            btn.disabled = false;
        },
        copyDatasetJsonl: async function () {
            const resp = await request('/api/chat/dataset.jsonl');
            if (!resp) return;
            try {
                await navigator.clipboard.writeText(await resp.text());
                App.notify('JSONL copiado para a área de transferência.', 'success');
            } catch (e) {
                App.notify('Não foi possível copiar. Use "Baixar .jsonl".', 'warning');
            }
        }
    };

    const actions = {
        'toggle': () => api.togglePanel(),
        'close': () => api.closePanel(),
        'new-session': () => api.startNewSession(),
        'open-training': () => api.openTrainingModal(),
        'close-training': () => api.closeTrainingModal(),
        'retrain': () => api.retrainModel(),
        'copy-jsonl': () => api.copyDatasetJsonl()
    };

    document.addEventListener('DOMContentLoaded', () => {
        const root = $('chat-widget');
        if (!root) return;

        root.addEventListener('click', event => {
            const action = event.target.closest('[data-chat]');
            if (action) return actions[action.dataset.chat] && actions[action.dataset.chat]();

            const prompt = event.target.closest('[data-chat-prompt]');
            if (prompt) return sendMessage(prompt.dataset.chatPrompt);

            const feedback = event.target.closest('[data-feedback-message]');
            if (feedback) return api.evaluateMessage(feedback.dataset.feedbackMessage, feedback.dataset.feedbackType);

            const pref = event.target.closest('[data-category-id]');
            if (pref && pref.closest('#chat-preferences-bar')) return api.togglePreference(pref.dataset.categoryId);

            // Clique no fundo escuro fecha o modal
            if (event.target.id === 'chat-training-modal') api.closeTrainingModal();
        });

        $('chat-form').addEventListener('submit', event => {
            event.preventDefault();
            sendMessage($('chat-input').value);
        });

        document.addEventListener('keydown', event => {
            if (event.key !== 'Escape') return;
            if (!$('chat-training-modal').classList.contains('hidden')) api.closeTrainingModal();
            else if (!$('chat-panel').classList.contains('hidden')) api.closePanel();
        });

        // Versão do modelo no botão flutuante, sem abrir o painel (falha aqui é silenciosa de propósito)
        fetch('/api/chat/state')
            .then(r => r.ok ? r.json() : null)
            .then(data => { if (data && data.trainingStatus) $('chat-floating-version').textContent = data.trainingStatus.modelVersion; })
            .catch(() => {});
    });

    return api;
})();
