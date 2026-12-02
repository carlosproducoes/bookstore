/*
 * Funções comuns a todas as páginas (carregado por fragments/layout.html :: head).
 *
 * App.notify(mensagem, tipo)       -> aviso flutuante. tipo: 'error' | 'warning' | 'success' | 'info'
 * App.notifyHttpError(resp)        -> aviso padrão para resposta não-OK de fetch (lê a mensagem do JSON de erro)
 * App.notifyNetworkError()         -> aviso padrão para falha de rede (servidor fora do ar, sem conexão)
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
