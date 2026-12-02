/*
 * Análise de vendas (admin/analytics/sales.html)
 *   - "Selecionar todas" / "Limpar seleção" das categorias;
 *   - impede consultar com período inválido (fim antes do início, mais que data-max-months meses)
 *     ou sem categoria, mostrando o erro junto ao campo (o servidor valida de novo);
 *   - desenha o gráfico de linhas. window.salesChartData e window.salesChartInstance
 *     são lidos pelos testes Selenium: não renomear.
 */
window.SalesAnalytics = (function () {
    const PALETTE = ['#4f46e5', '#059669', '#d97706', '#e11d48', '#0891b2', '#7c3aed', '#db2777', '#475569'];

    const brl = value => new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(Number(value || 0));

    function monthsCovered(start, end) {
        const [sy, sm] = start.split('-').map(Number);
        const [ey, em] = end.split('-').map(Number);
        return (ey - sy) * 12 + (em - sm) + 1;
    }

    function showError(el, message) {
        el.textContent = message || el.textContent;
        el.classList.toggle('hidden', !message);
    }

    function initForm() {
        const form = document.getElementById('sales-filter-form');
        if (!form) return;
        const start = document.getElementById('startDate');
        const end = document.getElementById('endDate');
        const periodError = document.getElementById('period-error');
        const categoriesError = document.getElementById('categories-error');
        const maxMonths = parseInt(form.dataset.maxMonths, 10) || 24;
        const checkboxes = () => form.querySelectorAll('.category-checkbox');

        start.addEventListener('change', () => { end.min = start.value; });

        form.querySelectorAll('[data-categories]').forEach(btn => {
            btn.addEventListener('click', () => {
                const all = btn.dataset.categories === 'all';
                checkboxes().forEach(cb => { cb.checked = all; });
                if (all) showError(categoriesError, null);
            });
        });
        checkboxes().forEach(cb => cb.addEventListener('change', () => showError(categoriesError, null)));

        form.addEventListener('submit', event => {
            let periodMessage = null;
            if (!start.value || !end.value) {
                periodMessage = 'Informe a data inicial e a data final.';
            } else if (end.value < start.value) {
                periodMessage = 'A data final não pode ser anterior à data inicial.';
            } else if (monthsCovered(start.value, end.value) > maxMonths) {
                periodMessage = 'O período pode ter no máximo ' + maxMonths + ' meses.';
            }
            const noCategory = !Array.from(checkboxes()).some(cb => cb.checked);

            showError(periodError, periodMessage);
            end.classList.toggle('field-invalid', !!periodMessage);
            categoriesError.classList.toggle('hidden', !noCategory);

            if (periodMessage || noCategory) {
                event.preventDefault();
                (periodMessage ? end : checkboxes()[0]).focus();
            }
        });
    }

    function renderChart(labels, series) {
        window.salesChartData = { type: 'line', labels: labels, series: series };
        const canvas = document.getElementById('salesLineChart');
        if (!canvas || typeof Chart === 'undefined') return;

        const datasets = series.map((serie, idx) => {
            const color = PALETTE[idx % PALETTE.length];
            return {
                label: serie.categoryName,
                data: serie.data.map(Number),
                borderColor: color,
                backgroundColor: color,
                borderWidth: 3,
                pointRadius: 4,
                pointHoverRadius: 6,
                tension: 0.25,
                fill: false
            };
        });

        window.salesChartInstance = new Chart(canvas, {
            type: 'line',
            data: { labels: labels, datasets: datasets },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: { mode: 'index', intersect: false },
                plugins: {
                    legend: { position: 'bottom', labels: { usePointStyle: true, padding: 16, font: { size: 13, weight: 'bold' } } },
                    tooltip: { callbacks: { label: ctx => ctx.dataset.label + ': ' + brl(ctx.parsed.y) } }
                },
                scales: {
                    x: { title: { display: true, text: 'Período (Mês/Ano)', font: { weight: 'bold' } } },
                    y: {
                        beginAtZero: true,
                        title: { display: true, text: 'Valor Total de Vendas (R$)', font: { weight: 'bold' } },
                        ticks: { callback: value => brl(value) }
                    }
                }
            }
        });
    }

    document.addEventListener('DOMContentLoaded', initForm);
    return { renderChart: renderChart };
})();
