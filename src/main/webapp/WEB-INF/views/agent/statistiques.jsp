<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Statistiques" scope="request"/>
<c:set var="activeMenu" value="statistiques" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<div class="ag-app">
    <%@ include file="/WEB-INF/views/layout/sidebar-agent.jspf" %>

    <main class="ag-main">
        <div class="mb-4">
            <h1 class="h3 fw-bold mb-1">Statistiques</h1>
            <p class="text-secondary mb-0">Clients, contrats et finances sur les 6 derniers mois. Données d'exemple.</p>
        </div>

        <div class="row g-3 mb-3">
            <div class="col-6 col-lg-3">
                <div class="ag-card">
                    <div class="text-secondary small">Clients</div>
                    <div class="fs-2 fw-bold">1 248</div>
                    <div class="text-secondary small">dont 37 nouveaux ce mois-ci</div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="ag-card">
                    <div class="text-secondary small">Contrats actifs</div>
                    <div class="fs-2 fw-bold">391</div>
                    <div class="text-secondary small">52 expirés · 18 résiliés</div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="ag-card">
                    <div class="text-secondary small">Primes (nov.)</div>
                    <div class="fs-2 fw-bold">52 k€</div>
                    <div class="text-secondary small">chiffre d'affaires du mois</div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="ag-card">
                    <div class="text-secondary small">Indemnisations (nov.)</div>
                    <div class="fs-2 fw-bold">21 k€</div>
                    <div class="text-secondary small">versées aux clients</div>
                </div>
            </div>
        </div>

        <div class="row g-3">
            <div class="col-lg-6">
                <div class="ag-card">
                    <h2 class="h6 fw-bold mb-3">Évolution du nombre de contrats</h2>
                    <canvas id="chartContrats" height="180"></canvas>
                </div>
            </div>
            <div class="col-lg-6">
                <div class="ag-card">
                    <h2 class="h6 fw-bold mb-3">Primes et indemnisations (k€)</h2>
                    <canvas id="chartFinances" height="180"></canvas>
                </div>
            </div>
        </div>
    </main>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script>
    var mois = ['juin', 'juil.', 'août', 'sept.', 'oct.', 'nov.'];

    new Chart(document.getElementById('chartContrats'), {
        type: 'line',
        data: {
            labels: mois,
            datasets: [{ label: 'Contrats', data: [310, 332, 351, 348, 372, 391],
                         borderColor: '#0b6e6e', backgroundColor: '#0b6e6e', tension: 0.3 }]
        },
        options: { plugins: { legend: { display: false } } }
    });

    new Chart(document.getElementById('chartFinances'), {
        type: 'bar',
        data: {
            labels: mois,
            datasets: [
                { label: 'Primes', data: [41, 44, 46, 45, 49, 52], backgroundColor: '#0b6e6e' },
                { label: 'Indemnisations', data: [18, 22, 15, 24, 19, 21], backgroundColor: '#f0b44c' }
            ]
        }
    });
</script>
</body>
</html>