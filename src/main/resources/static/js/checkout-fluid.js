/*
 * Checkout (customer-checkout.html): recalcula o resumo sem recarregar a página.
 *   - endereço, cupons e valor de cada cartão vão para /checkout/api/** e o resumo é atualizado;
 *   - o valor do cartão é enviado ao digitar (com espera curta) e ao sair do campo;
 *   - "Usar valor restante" soma o que falta distribuir ao cartão escolhido;
 *   - falhas de rede/servidor aparecem como aviso padrão (App.notifyHttpError / App.notifyNetworkError).
 */
document.addEventListener('DOMContentLoaded', function () {
    const SELECTED = ['border-slate-900', 'bg-slate-50'];
    const TYPING_DELAY_MS = 700;

    const loader = document.getElementById('checkout-loader');
    const banner = document.getElementById('global-error-banner');
    const balanceRaw = document.getElementById('summary-balanceDue-raw');
    let pending = 0;

    function setLoading(on) {
        pending += on ? 1 : -1;
        loader.classList.toggle('hidden', pending <= 0);
    }

    function setText(id, value) {
        const el = document.getElementById(id);
        if (el && value != null) el.textContent = value;
    }

    function clearErrors() {
        document.querySelectorAll('.js-field-error').forEach(el => el.remove());
        document.querySelectorAll('[data-card-payment].field-invalid').forEach(el => el.classList.remove('field-invalid'));
        banner.classList.add('hidden');
        banner.querySelector('span:last-child').textContent = '';
    }

    function showFieldError(fieldId, message) {
        const field = document.getElementById(fieldId);
        if (!field) return;
        if (field.matches('input')) field.classList.add('field-invalid');
        const msg = document.createElement('p');
        msg.className = 'field-error js-field-error';
        msg.textContent = message;
        const wrapper = field.closest('div.relative');
        (wrapper ? wrapper.parentNode : field.parentNode).appendChild(msg);
    }

    function updateSummary(data) {
        if (!data) return;
        clearErrors();

        const t = data.totals || {};
        setText('summary-subtotal', t.subtotalFormatted);
        setText('summary-freight', t.freightFormatted);
        setText('summary-discounts', t.discountsFormatted);
        setText('summary-remainder', t.remainderFormatted);
        setText('summary-cards', t.cardsTotalFormatted);
        setText('summary-balanceDue', t.balanceDueFormatted);
        if (t.balanceDueRaw != null) balanceRaw.value = t.balanceDueRaw;

        if (!data.success && data.errors) {
            data.errors.forEach(err => {
                if (err.type === 'GLOBAL') {
                    banner.classList.remove('hidden');
                    const span = banner.querySelector('span:last-child');
                    span.textContent = span.textContent ? span.textContent + ' ' + err.message : err.message;
                } else if (err.type === 'FIELD') {
                    showFieldError(err.fieldId, err.message);
                }
            });
        }
    }

    async function sendAjax(url, payload) {
        setLoading(true);
        try {
            const response = await fetch(url, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const data = await response.json().catch(() => null);
            if (!response.ok && !(data && data.totals)) {
                await App.notifyHttpError(response);
                return;
            }
            updateSummary(data);
        } catch (error) {
            App.notifyNetworkError();
        } finally {
            setLoading(false);
        }
    }

    function select(cards, chosen) {
        cards.forEach(el => el.classList.remove(...SELECTED));
        if (chosen) chosen.classList.add(...SELECTED);
    }

    /* 1. Endereço */
    document.querySelectorAll('input[name="addressId"]').forEach(radio => {
        radio.addEventListener('change', e => {
            select(document.querySelectorAll('.address-card'), e.target.closest('.address-card'));
            sendAjax('/checkout/api/address/select', { addressId: parseInt(e.target.value, 10) });
        });
    });

    /* 2. Cupons */
    function selectedCoupons() {
        const promo = document.querySelector('input[name="promotionalCouponId"]:checked');
        return {
            promotionalCouponId: promo && promo.value ? parseInt(promo.value, 10) : null,
            exchangeCouponIds: Array.from(document.querySelectorAll('input[name="exchangeCouponIds"]:checked'))
                .map(el => parseInt(el.value, 10))
        };
    }

    document.querySelectorAll('input[name="promotionalCouponId"]').forEach(radio => {
        radio.addEventListener('change', e => {
            select(document.querySelectorAll('.promo-card'), e.target.closest('.promo-card'));
            sendAjax('/checkout/api/coupons/apply', selectedCoupons());
        });
    });

    document.querySelectorAll('input[name="exchangeCouponIds"]').forEach(check => {
        check.addEventListener('change', e => {
            e.target.closest('.exchange-card').classList.toggle(SELECTED[0], e.target.checked);
            e.target.closest('.exchange-card').classList.toggle(SELECTED[1], e.target.checked);
            sendAjax('/checkout/api/coupons/apply', selectedCoupons());
        });
    });

    /* 3. Valor por cartão */
    const lastSent = new Map();
    const timers = new Map();

    function sendCardValue(input) {
        clearTimeout(timers.get(input));
        const value = input.value === '' ? 0 : parseFloat(input.value);
        if (lastSent.get(input) === value) return;
        lastSent.set(input, value);
        const box = input.closest('.grid');
        if (box) {
            box.classList.toggle(SELECTED[0], value > 0);
            box.classList.toggle(SELECTED[1], value > 0);
        }
        sendAjax('/checkout/api/cards/update-payment', {
            cardId: parseInt(input.dataset.cardPayment, 10),
            paymentValue: value || 0
        });
    }

    document.querySelectorAll('[data-card-payment]').forEach(input => {
        lastSent.set(input, input.value === '' ? 0 : parseFloat(input.value));
        input.addEventListener('change', () => sendCardValue(input));
        input.addEventListener('input', () => {
            clearTimeout(timers.get(input));
            timers.set(input, setTimeout(() => sendCardValue(input), TYPING_DELAY_MS));
        });
    });

    document.querySelectorAll('[data-fill-remaining]').forEach(btn => {
        btn.addEventListener('click', () => {
            const input = document.getElementById(btn.dataset.fillRemaining);
            if (!input) return;
            const current = parseFloat(input.value) || 0;
            const balance = parseFloat(balanceRaw.value) || 0;
            if (balance <= 0) {
                App.notify('Não falta nada a distribuir entre os cartões.', 'info');
                return;
            }
            input.value = (current + balance).toFixed(2);
            sendCardValue(input);
        });
    });
});
