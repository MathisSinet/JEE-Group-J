/* ==========================================================================
   AssurGest - charts.js
   Initialise les graphiques du tableau de bord (Chart.js 4, chart.js chargé avant).

   Dans la JSP (admin/dashboard.jsp, agent/statistiques.jsp), en fin de page :

     <canvas id="chart-contrats"  data-chart="contrats"></canvas>
     <canvas id="chart-finances"  data-chart="finances"></canvas>
     <canvas id="chart-types"     data-chart="types"></canvas>

     <script src="${pageContext.request.contextPath}/assets/js/chart.js"></script>
     <script>window.AG_STATS_URL = "${pageContext.request.contextPath}/admin/stats/data";</script>
     <script src="${pageContext.request.contextPath}/assets/js/charts.js"></script>

   La servlet /admin/stats/data renvoie du JSON de la forme :

     {
       "mois":          ["mai", "juin", "juil.", "août", "sept.", "oct."],
       "contrats":      [310, 332, 351, 349, 372, 391],
       "primes":        [41, 44, 46, 45, 49, 52],          // en k€
       "indemnisations":[18, 22, 15, 24, 19, 21],          // en k€
       "types": { "Automobile": 38, "Habitation": 27, "Santé": 16,
                  "Voyage": 10, "Professionnelle": 9 }     // répartition clients
     }

   Sans AG_STATS_URL, le script cherche un JSON inline :
     <script type="application/json" id="stats-data"> ... </script>
   ========================================================================== */
(function () {
    'use strict';

    if (typeof Chart === 'undefined') {
        console.error('charts.js : Chart.js n\'est pas chargé (chart.js doit précéder charts.js).');
        return;
    }

    // Palette alignée sur app.css
    var COLORS = {
        primary: '#0B6E6E',
        amber: '#F2B450',
        grid: '#DDE3EA',
        text: '#566170',
        types: ['#0B6E6E', '#F2B450', '#3F6FB5', '#8B6BC9', '#C2563E']
    };

    Chart.defaults.font.family = "'IBM Plex Sans', system-ui, sans-serif";
    Chart.defaults.font.size = 12;
    Chart.defaults.color = COLORS.text;
    Chart.defaults.maintainAspectRatio = false;

    var charts = {};

    function gridOptions() {
        return {
            x: { grid: { display: false } },
            y: { beginAtZero: false, grid: { color: COLORS.grid } }
        };
    }

    // ---- Évolution du nombre de contrats (courbe) ----
    function buildContrats(canvas, d) {
        return new Chart(canvas, {
            type: 'line',
            data: {
                labels: d.mois,
                datasets: [{
                    label: 'Contrats',
                    data: d.contrats,
                    borderColor: COLORS.primary,
                    backgroundColor: COLORS.primary,
                    borderWidth: 3,
                    tension: 0.25,
                    pointRadius: 4.5,
                    pointBackgroundColor: '#FFFFFF',
                    pointBorderColor: COLORS.primary,
                    pointBorderWidth: 2.5
                }]
            },
            options: {
                plugins: { legend: { display: false } },
                scales: gridOptions()
            }
        });
    }

    // ---- Primes et indemnisations (barres groupées) ----
    function buildFinances(canvas, d) {
        var scales = gridOptions();
        scales.y.beginAtZero = true;
        scales.y.title = { display: true, text: 'k€' };
        return new Chart(canvas, {
            type: 'bar',
            data: {
                labels: d.mois,
                datasets: [
                    { label: 'Primes', data: d.primes, backgroundColor: COLORS.primary, borderRadius: 3 },
                    { label: 'Indemnisations', data: d.indemnisations, backgroundColor: COLORS.amber, borderRadius: 3 }
                ]
            },
            options: {
                plugins: { legend: { position: 'bottom' } },
                scales: scales
            }
        });
    }

    // ---- Répartition des clients par type d'assurance (barres horizontales) ----
    function buildTypes(canvas, d) {
        var labels = Object.keys(d.types || {});
        var values = labels.map(function (k) { return d.types[k]; });
        return new Chart(canvas, {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Part des clients (%)',
                    data: values,
                    backgroundColor: COLORS.primary,
                    borderRadius: 3
                }]
            },
            options: {
                indexAxis: 'y',
                plugins: { legend: { display: false } },
                scales: {
                    x: { beginAtZero: true, grid: { color: COLORS.grid }, ticks: { callback: function (v) { return v + ' %'; } } },
                    y: { grid: { display: false } }
                }
            }
        });
    }

    var BUILDERS = { contrats: buildContrats, finances: buildFinances, types: buildTypes };

    function render(data) {
        var canvases = document.querySelectorAll('canvas[data-chart]');
        Array.prototype.forEach.call(canvases, function (canvas) {
            var name = canvas.getAttribute('data-chart');
            var build = BUILDERS[name];
            if (!build) { return; }
            // Hauteur fixe du conteneur : le <canvas> doit être dans un parent avec une hauteur (voir .ag-chart-box)
            if (charts[name]) { charts[name].destroy(); }
            charts[name] = build(canvas, data);
        });
    }

    function readInline() {
        var el = document.getElementById('stats-data');
        return el ? JSON.parse(el.textContent) : null;
    }

    function init() {
        if (window.AG_STATS_URL) {
            fetch(window.AG_STATS_URL, { headers: { 'Accept': 'application/json' }, credentials: 'same-origin' })
                .then(function (r) {
                    if (!r.ok) { throw new Error('HTTP ' + r.status); }
                    return r.json();
                })
                .then(render)
                .catch(function (e) { console.error('charts.js : chargement des statistiques impossible', e); });
            return;
        }
        var inline = readInline();
        if (inline) { render(inline); }
        else { console.warn('charts.js : aucune source de données (AG_STATS_URL ou #stats-data).'); }
    }

    // Permet de rafraîchir depuis un autre script (ex. changement de période) : AGCharts.reload(url)
    window.AGCharts = {
        reload: function (url) {
            window.AG_STATS_URL = url;
            init();
        }
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }
})();