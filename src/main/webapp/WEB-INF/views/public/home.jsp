<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% request.setAttribute("pageTitle", "Accueil"); %>
<%@ include file="/WEB-INF/views/layout/public-header.jspf" %>

<section style="background: linear-gradient(rgba(21,32,43,.75), rgba(21,32,43,.75)),
        url('${pageContext.request.contextPath}/img/hero.jpg') center/cover no-repeat;
        color: #fff; padding: 6rem 0;">
    <div class="container">
        <h1 class="fw-bold display-5">Vos contrats, vos garanties et vos sinistres au même endroit.</h1>
        <p class="mt-3 fs-5" style="color: #c5cdd8; max-width: 36rem;">
            Consultez vos contrats, déclarez un sinistre en quelques minutes
            et posez vos questions à l'assistant.
        </p>
        <div class="mt-4 d-flex gap-2 flex-wrap">
            <a class="btn btn-primary btn-lg" href="${pageContext.request.contextPath}/register">Créer un compte</a>
            <a class="btn btn-outline-light btn-lg" href="${pageContext.request.contextPath}/login">Se connecter</a>
        </div>
    </div>
</section>

<section class="container py-5">
    <h2 class="h3 fw-bold mb-4">Nos assurances</h2>
    <div class="row g-3">
        <div class="col-6 col-md">
            <div class="type-tile" style="background-image: url('${pageContext.request.contextPath}/img/types/auto.png');">
                <span>Automobile</span>
            </div>
        </div>
        <div class="col-6 col-md">
            <div class="type-tile" style="background-image: url('${pageContext.request.contextPath}/img/types/habitation.jpg');">
                <span> Habitation </span>
            </div>
        </div>
        <div class="col-6 col-md">
            <div class="type-tile" style="background-image: url('${pageContext.request.contextPath}/img/types/sante.jpg');">
                <span>Santé</span>
            </div>
        </div>
        <div class="col-6 col-md">
             <div class="type-tile" style="background-image: url('${pageContext.request.contextPath}/img/types/voyage.jpg');">
                <span>Voyage</span>
            </div>
        </div>
        <div class="col-6 col-md">
            <div class="type-tile" style="background-image: url('${pageContext.request.contextPath}/img/types/pro.jpg');">
                <span>Professionnelle</span>
            </div>
        </div>
    </div>
</section>


    <section class="container pb-5">
        <h2 class="h3 fw-bold mb-4">Comment ça marche</h2>
        <div class="row align-items-center text-center g-4">

            <div class="col-md">
                <span class="step-circle">1</span>
                <h3 class="h6 fw-bold mt-3">Créez votre compte</h3>
                <p class="text-secondary mb-0">Inscrivez-vous et retrouvez vos contrats et garanties dans votre espace.</p>
            </div>

            <div class="col-md-auto step-arrow">
                <i class="bi bi-arrow-right d-none d-md-inline"></i>
                <i class="bi bi-arrow-down d-md-none"></i>
            </div>

            <div class="col-md">
                <span class="step-circle">2</span>
                <h3 class="h6 fw-bold mt-3">Déclarez un sinistre</h3>
                <p class="text-secondary mb-0">Remplissez le formulaire, joignez vos pièces et suivez l'avancement.</p>
            </div>

            <div class="col-md-auto step-arrow">
                <i class="bi bi-arrow-right d-none d-md-inline"></i>
                <i class="bi bi-arrow-down d-md-none"></i>
            </div>

            <div class="col-md">
                <span class="step-circle">3</span>
                <h3 class="h6 fw-bold mt-3">Posez vos questions</h3>
                <p class="text-secondary mb-0">L'assistant IA répond sur vos contrats, garanties et sinistres.</p>
            </div>

        </div>
    </section>

    <section class="container py-5">
        <div class="row align-items-center g-5">
            <div class="col-lg-6">
                <div class="text-uppercase fw-semibold small" style="color: var(--ag-teal);">Nos statistiques</div>
                <h2 class="fw-bold mt-2" style="font-family: Georgia, serif; font-size: 2.6rem; color: var(--ag-navy);">
                    Parce qu'on ne vous promet pas la lune…
                </h2>
                <p class="text-secondary mt-3">
                    Choisir Haddachurance, c'est choisir une assurance très très cher puisqu'on a aucun client

                </p>
                <a class="btn btn-outline-primary btn-lg mt-3" href="${pageContext.request.contextPath}/register">
                    <i class="bi bi-person-plus"></i> Créer un compte
                </a>
            </div>

            <div class="col-lg-6">
                <div class="p-4 p-lg-5 rounded-4"
                     style="background: linear-gradient(rgba(243,244,248,.85), rgba(243,244,248,.85)),
                            url('${pageContext.request.contextPath}/img/stats-bg.png') center/cover no-repeat;">
                    <div class="mb-4">
                        <span style="font-family: Georgia, serif; font-size: 3.5rem; font-weight: 700; color: var(--ag-navy);">Dernier</span>
                        <span class="fw-semibold fs-5" style="color: var(--ag-teal);">assureur de France au classement</span>
                    </div>
                    <div class="mb-4">
                        <span style="font-family: Georgia, serif; font-size: 3.5rem; font-weight: 700; color: var(--ag-navy);">6</span>
                        <span class="fw-semibold fs-5" style="color: var(--ag-teal);">conseillers qui n'ont aucune expérience</span>
                    </div>
                    <div class="mb-0">
                        <span style="font-family: Georgia, serif; font-size: 3.5rem; font-weight: 700; color: var(--ag-navy);">1</span>
                        <span class="fw-semibold fs-5" style="color: var(--ag-teal);">agence : CY 113 (uniquement le mercredi de 13h à 14h30)</span>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="container pb-5">
        <h2 class="h3 fw-bold mb-4">Nos garanties</h2>
        <div class="row g-3">
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-people fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Responsabilité civile</h3>
                    <p class="text-secondary small mb-0">Couvre les dommages causés à autrui.</p>
                </div>
            </div>
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-lock fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Vol</h3>
                    <p class="text-secondary small mb-0">Protège vos biens en cas de vol ou de cambriolage.</p>
                </div>
            </div>
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-fire fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Incendie</h3>
                    <p class="text-secondary small mb-0">Indemnise les dégâts causés par un incendie.</p>
                </div>
            </div>
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-bandaid fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Accident</h3>
                    <p class="text-secondary small mb-0">Prend en charge les suites d'un accident corporel ou matériel.</p>
                </div>
            </div>
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-droplet fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Dégâts des eaux</h3>
                    <p class="text-secondary small mb-0">Couvre fuites, infiltrations et réparations.</p>
                </div>
            </div>
            <div class="col-6 col-md-4">
                <div class="ag-card h-100">
                    <i class="bi bi-headset fs-2" style="color: var(--ag-teal);"></i>
                    <h3 class="h6 fw-bold mt-2">Assistance</h3>
                    <p class="text-secondary small mb-0">Une aide rapide en cas de panne ou d'imprévu.</p>
                </div>
            </div>
        </div>
    </section>
<%@ include file="/WEB-INF/views/layout/public-footer.jspf" %>