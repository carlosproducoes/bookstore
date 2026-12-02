document.addEventListener('DOMContentLoaded', function() {
    const loader = document.getElementById('checkout-loader');
    
    function showLoader() { loader.classList.remove('hidden'); }
    function hideLoader() { loader.classList.add('hidden'); }

    function updateSummary(data) {
        if (!data) return;
        
        document.querySelectorAll('.field-error').forEach(el => el.remove());
        document.querySelectorAll('.border-rose-500').forEach(el => el.classList.remove('border-rose-500'));
        const globalBanner = document.getElementById('global-error-banner');
        globalBanner.classList.add('hidden');
        globalBanner.querySelector('span').innerText = '';

        const totals = data.totals;
        document.getElementById('summary-freight').innerText = totals.freightFormatted;
        document.getElementById('summary-discounts').innerText = totals.discountsFormatted;
        document.getElementById('summary-remainder').innerText = totals.remainderFormatted;        document.getElementById('summary-cards').innerText = totals.cardsTotalFormatted;        document.getElementById('summary-balanceDue').innerText = totals.balanceDueFormatted;

        if (!data.success && data.errors) {
            data.errors.forEach(err => {
                if (err.type === 'GLOBAL') {
                    globalBanner.classList.remove('hidden');
                    globalBanner.querySelector('span').innerText = err.message;
                } else if (err.type === 'FIELD') {
                    const field = document.getElementById(err.fieldId);
                    if (field) {
                        // Se o campo for o input de cartao, pintamos o wrapper/input
                        field.classList.add('border-rose-500');
                        const errMsg = document.createElement('div');
                        errMsg.className = 'field-error text-xs text-rose-600 mt-1 font-semibold';
                        errMsg.innerText = err.message;
                        // Anexa apos o input (ou apos a div relative do R$)
                        field.closest('div.relative') ? field.closest('div.relative').parentNode.appendChild(errMsg) : field.parentNode.appendChild(errMsg);
                    }
                }
            });
        }
    }

    async function sendAjax(url, payload) {
        showLoader();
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
            console.error('AJAX Error:', error);
            App.notifyNetworkError();
        } finally {
            hideLoader();
        }
    }

    document.querySelectorAll('input[name="addressId"]').forEach(radio => {
        radio.addEventListener('change', (e) => {
            document.querySelectorAll('.address-card').forEach(el => el.classList.remove('border-slate-900', 'bg-slate-50'));
            e.target.closest('.address-card').classList.add('border-slate-900', 'bg-slate-50');
            sendAjax('/checkout/api/address/select', { addressId: parseInt(e.target.value) });
        });
    });

    function getSelectedCoupons() {
        const promo = document.querySelector('input[name="promotionalCouponId"]:checked');
        const exchanges = Array.from(document.querySelectorAll('input[name="exchangeCouponIds"]:checked')).map(el => parseInt(el.value));
        return {
            promotionalCouponId: promo ? parseInt(promo.value) : null,
            exchangeCouponIds: exchanges
        };
    }

    document.querySelectorAll('input[name="promotionalCouponId"]').forEach(radio => {
        radio.addEventListener('change', (e) => {
            document.querySelectorAll('.promo-card').forEach(el => el.classList.remove('border-slate-900', 'bg-slate-50'));
            e.target.closest('.promo-card').classList.add('border-slate-900', 'bg-slate-50');
            sendAjax('/checkout/api/coupons/apply', getSelectedCoupons());
        });
    });

    document.querySelectorAll('input[name="exchangeCouponIds"]').forEach(check => {
        check.addEventListener('change', (e) => {
            if(e.target.checked) e.target.closest('.exchange-card').classList.add('border-slate-900', 'bg-slate-50');
            else e.target.closest('.exchange-card').classList.remove('border-slate-900', 'bg-slate-50');
            sendAjax('/checkout/api/coupons/apply', getSelectedCoupons());
        });
    });

    window.removePromotionalCoupon = function() {
        document.querySelectorAll('input[name="promotionalCouponId"]').forEach(el => {
            el.checked = false;
            el.closest('.promo-card').classList.remove('border-slate-900', 'bg-slate-50');
        });
        sendAjax('/checkout/api/coupons/apply', getSelectedCoupons());
    };

    window.updateCardPaymentAjax = function(cardId, value) {
        sendAjax('/checkout/api/cards/update-payment', { cardId: cardId, paymentValue: value || 0 });
    };
});
