/*
 * Funções comuns a todas as páginas (carregado por fragments/layout.html :: head). Ver docs/UI_GUIDELINES.md.
 *
 * Avisos
 *   App.notify(mensagem, tipo)   -> aviso flutuante. tipo: 'error' | 'warning' | 'success' | 'info'
 *   App.notifyHttpError(resp)    -> aviso padrão para resposta não-OK de fetch (lê a mensagem do JSON de erro)
 *   App.notifyNetworkError()     -> aviso padrão para falha de rede (servidor fora do ar, sem conexão)
 *
 * Comportamentos por atributo (sem JS na página):
 *   data-mask="cpf|phone|cep|digits"      -> máscara de digitação
 *   data-confirm="Texto do 2º clique"     -> confirmação em dois cliques (substitui o confirm() nativo)
 *   data-toggle-target="id-do-elemento"   -> mostra/oculta o elemento (classe hidden) e atualiza aria-expanded
 *   [data-address-fields] .state-select / .city-select -> estados e cidades locais (/data/municipios/UF.json)
 *   data-password-rules="id-da-lista"   -> marca ao vivo as regras da senha (itens [data-rule] da lista)
 *   data-password-confirm="id-da-senha" -> confere a confirmação com a senha (mensagem em #<id>-match)
 *   data-qty-step="1|-1"                -> botão +/− de quantidade (respeita min/max do input[type=number] do mesmo form
 *                                          ou de data-qty-target="id"); data-qty-submit envia o form quando o valor muda
 *   data-qty-autosubmit                 -> no input de quantidade: envia o form ao alterar o valor digitado
 *   data-countdown-seconds="N"          -> contagem regressiva mm:ss no próprio elemento; data-countdown-warn="id" mostra o
 *                                          elemento quando faltar 5 min ou menos; ao zerar, recarrega a página
 */
window.App = window.App || {};

(function (App) {
    const STYLES = {
        error:   'border-rose-200 bg-rose-50 text-rose-800',
        warning: 'border-amber-200 bg-amber-50 text-amber-900',
        success: 'border-emerald-200 bg-emerald-50 text-emerald-800',
        info:    'border-slate-200 bg-white text-slate-800'
    };

    function container() {
        let box = document.getElementById('app-notify-container');
        if (!box) {
            box = document.createElement('div');
            box.id = 'app-notify-container';
            box.className = 'fixed inset-x-4 top-4 z-[100] flex flex-col items-end gap-2 sm:left-auto sm:right-4 sm:w-96';
            box.setAttribute('aria-live', 'polite');
            document.body.appendChild(box);
        }
        return box;
    }

    App.notify = function (message, type) {
        const kind = STYLES[type] ? type : 'info';
        const toast = document.createElement('div');
        toast.className = 'app-notify w-full rounded-xl border px-4 py-3 text-sm font-semibold shadow-lg flex items-start gap-3 ' + STYLES[kind];
        toast.setAttribute('role', kind === 'error' ? 'alert' : 'status');

        const text = document.createElement('span');
        text.className = 'flex-1';
        text.textContent = message;

        const close = document.createElement('button');
        close.type = 'button';
        close.className = 'opacity-60 hover:opacity-100';
        close.setAttribute('aria-label', 'Fechar aviso');
        close.textContent = '×';
        close.addEventListener('click', () => toast.remove());

        toast.append(text, close);
        container().appendChild(toast);
        setTimeout(() => toast.remove(), kind === 'error' ? 8000 : 4000);
    };

    App.notifyHttpError = async function (response) {
        let message = null;
        try {
            const data = await response.clone().json();
            message = data.message || data.error || null;
            if (data.reference) message = (message ? message + ' ' : '') + '(ref. ' + data.reference + ')';
        } catch (ignored) { /* resposta sem JSON */ }
        App.notify(message || ('Não foi possível concluir a operação (erro ' + response.status + '). Tente novamente.'), 'error');
    };

    App.notifyNetworkError = function () {
        App.notify('Sem resposta do servidor. Verifique se a aplicação está rodando e tente novamente.', 'error');
    };
})(window.App);


/* ---------- Máscaras ---------- */
(function (App) {
    const MASKS = {
        cpf: d => d.slice(0, 11)
            .replace(/(\d{3})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d)/, '$1.$2')
            .replace(/(\d{3})(\d{1,2})$/, '$1-$2'),
        phone: d => d.length <= 8
            ? d.slice(0, 8).replace(/(\d{4})(\d)/, '$1-$2')
            : d.slice(0, 9).replace(/(\d{5})(\d)/, '$1-$2'),
        cep: d => d.slice(0, 8).replace(/(\d{5})(\d)/, '$1-$2'),
        digits: d => d
    };

    App.applyMask = function (input) {
        const mask = MASKS[input.dataset.mask];
        if (!mask) return;
        const masked = mask(input.value.replace(/\D/g, ''));
        if (input.value !== masked) input.value = masked;
    };

    document.addEventListener('input', e => {
        if (e.target.matches && e.target.matches('[data-mask]')) App.applyMask(e.target);
    });
    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-mask]').forEach(App.applyMask);
    });
})(window.App);

/* ---------- Confirmação em dois cliques ---------- */
(function () {
    const TIMEOUT_MS = 4000;
    document.addEventListener('click', e => {
        const btn = e.target.closest && e.target.closest('[data-confirm]');
        if (!btn) return;
        if (btn.dataset.confirmArmed === 'true') {
            btn.dataset.confirmArmed = 'false';
            return; // segundo clique: segue a ação normal (submit/link)
        }
        e.preventDefault();
        e.stopImmediatePropagation();
        btn.dataset.confirmArmed = 'true';
        btn.dataset.confirmOriginal = btn.innerHTML;
        btn.textContent = btn.dataset.confirm || 'Clique de novo para confirmar';
        btn.classList.add('ring-2', 'ring-rose-400', 'ring-offset-1');
        btn.setAttribute('aria-live', 'polite');
        setTimeout(() => {
            if (btn.dataset.confirmArmed !== 'true') return;
            btn.dataset.confirmArmed = 'false';
            btn.innerHTML = btn.dataset.confirmOriginal;
            btn.classList.remove('ring-2', 'ring-rose-400', 'ring-offset-1');
        }, TIMEOUT_MS);
    }, true);
})();

/* ---------- Mostrar/ocultar seção ---------- */
(function () {
    document.addEventListener('click', e => {
        const trigger = e.target.closest && e.target.closest('[data-toggle-target]');
        if (!trigger) return;
        const target = document.getElementById(trigger.dataset.toggleTarget);
        if (!target) return;
        e.preventDefault();
        const nowHidden = target.classList.toggle('hidden');
        trigger.setAttribute('aria-expanded', String(!nowHidden));
    });
})();

/* ---------- Estados e cidades (fragments/address-fields.html) ---------- */
(function () {
    const STATES = { AC: 'Acre', AL: 'Alagoas', AP: 'Amapá', AM: 'Amazonas', BA: 'Bahia', CE: 'Ceará', DF: 'Distrito Federal',
        ES: 'Espírito Santo', GO: 'Goiás', MA: 'Maranhão', MT: 'Mato Grosso', MS: 'Mato Grosso do Sul', MG: 'Minas Gerais',
        PA: 'Pará', PB: 'Paraíba', PR: 'Paraná', PE: 'Pernambuco', PI: 'Piauí', RJ: 'Rio de Janeiro', RN: 'Rio Grande do Norte',
        RS: 'Rio Grande do Sul', RO: 'Rondônia', RR: 'Roraima', SC: 'Santa Catarina', SP: 'São Paulo', SE: 'Sergipe', TO: 'Tocantins' };

    function option(value, text) {
        const o = document.createElement('option');
        o.value = value;
        o.textContent = text;
        return o;
    }

    async function loadCities(stateSelect, citySelect, selectedCity) {
        citySelect.replaceChildren(option('', stateSelect.value ? 'Carregando cidades...' : 'Selecione o estado primeiro'));
        if (!stateSelect.value) { citySelect.disabled = true; return; }
        citySelect.disabled = true;
        try {
            const response = await fetch(`/data/municipios/${stateSelect.value}.json`);
            if (!response.ok) throw new Error('HTTP ' + response.status);
            const cities = await response.json();
            citySelect.replaceChildren(option('', 'Selecione a cidade'), ...cities.map(c => option(c.nome, c.nome)));
            if (selectedCity) citySelect.value = selectedCity;
        } catch (err) {
            citySelect.replaceChildren(option('', 'Não foi possível carregar as cidades'));
            window.App.notify('Não foi possível carregar a lista de cidades.', 'error');
        } finally {
            citySelect.disabled = stateSelect.disabled; // respeita seção desativada (ex.: cobrança = entrega)
        }
    }

    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-address-fields]').forEach(group => {
            const stateSelect = group.querySelector('.state-select');
            const citySelect = group.querySelector('.city-select');
            if (!stateSelect || !citySelect) return;
            const selectedState = stateSelect.dataset.selected || stateSelect.value;
            const selectedCity = citySelect.dataset.selected || citySelect.value;
            Object.entries(STATES).forEach(([uf, name]) => stateSelect.append(option(uf, `${name} (${uf})`)));
            stateSelect.value = selectedState || '';
            stateSelect.addEventListener('change', () => loadCities(stateSelect, citySelect, null));
            loadCities(stateSelect, citySelect, selectedCity);
        });
    });
})();

/* ---------- Regras de senha ao vivo ---------- */
(function () {
    const RULES = {
        length:  v => v.length >= 8,
        upper:   v => /[A-Z]/.test(v),
        lower:   v => /[a-z]/.test(v),
        special: v => /[^A-Za-z0-9]/.test(v)
    };

    function checkRules(input) {
        const list = document.getElementById(input.dataset.passwordRules);
        if (!list) return;
        list.querySelectorAll('[data-rule]').forEach(item => {
            const ok = RULES[item.dataset.rule] ? RULES[item.dataset.rule](input.value) : false;
            item.classList.toggle('text-emerald-700', ok);
            item.classList.toggle('text-slate-500', !ok);
            item.querySelector('[data-rule-icon]').textContent = ok ? '✓' : '•';
        });
    }

    function checkConfirm(input) {
        const password = document.getElementById(input.dataset.passwordConfirm);
        const message = document.getElementById(input.id + '-match');
        if (!password || !message) return;
        const filled = input.value.length > 0;
        const same = filled && input.value === password.value;
        message.hidden = !filled;
        message.textContent = same ? '✓ As senhas conferem' : 'As senhas não conferem';
        message.className = 'mt-1 text-xs font-semibold ' + (same ? 'text-emerald-700' : 'text-rose-600');
        input.setCustomValidity(filled && !same ? 'As senhas não conferem' : '');
    }

    document.addEventListener('input', e => {
        const t = e.target;
        if (!t.matches) return;
        if (t.matches('[data-password-rules]')) {
            checkRules(t);
            document.querySelectorAll(`[data-password-confirm="${t.id}"]`).forEach(checkConfirm);
        }
        if (t.matches('[data-password-confirm]')) checkConfirm(t);
    });
})();

/* ---------- Quantidade (+ / −) ---------- */
(function () {
    function clamp(input, value) {
        const min = input.min !== '' ? parseInt(input.min, 10) : 1;
        const max = input.max !== '' ? parseInt(input.max, 10) : Infinity;
        return Math.min(max, Math.max(min, value));
    }

    document.addEventListener('click', e => {
        const btn = e.target.closest && e.target.closest('[data-qty-step]');
        if (!btn) return;
        const input = btn.dataset.qtyTarget
            ? document.getElementById(btn.dataset.qtyTarget)
            : btn.closest('form') && btn.closest('form').querySelector('input[type="number"]');
        if (!input) return;
        const current = parseInt(input.value, 10) || 1;
        const next = clamp(input, current + parseInt(btn.dataset.qtyStep, 10));
        if (next === current) return;
        input.value = next;
        if (btn.hasAttribute('data-qty-submit') && input.form) input.form.submit();
    });

    document.addEventListener('change', e => {
        const input = e.target;
        if (!input.matches || !input.matches('[data-qty-autosubmit]')) return;
        input.value = clamp(input, parseInt(input.value, 10) || 1);
        if (input.form) input.form.submit();
    });
})();

/* ---------- Contagem regressiva ---------- */
(function () {
    const WARN_SECONDS = 5 * 60;

    function format(total) {
        const m = Math.floor(total / 60);
        const s = total % 60;
        return String(m).padStart(2, '0') + ':' + String(s).padStart(2, '0');
    }

    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('[data-countdown-seconds]').forEach(el => {
            const initial = parseInt(el.dataset.countdownSeconds, 10) || 0;
            const endsAt = Date.now() + initial * 1000;
            const warn = el.dataset.countdownWarn ? document.getElementById(el.dataset.countdownWarn) : null;
            const tick = () => {
                const left = Math.max(0, Math.round((endsAt - Date.now()) / 1000));
                el.textContent = format(left);
                if (warn && left <= WARN_SECONDS) warn.hidden = false;
                if (left === 0) {
                    clearInterval(timer);
                    if (initial > 0) setTimeout(() => window.location.reload(), 1000); // evita recarregar em loop
                }
            };
            const timer = setInterval(tick, 1000);
            tick();
        });
    });
})();
