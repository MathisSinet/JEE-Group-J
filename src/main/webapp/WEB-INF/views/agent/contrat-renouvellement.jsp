<%--
  Created by IntelliJ IDEA.
  User: cytech
  Date: 28/11/2026
  Time: 13:42
  To change this template use File | Settings | File Templates.
--%>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Renouveler un contrat" scope="request"/>
<c:set var="activeMenu" value="contrats" scope="request"/>

<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="/WEB-INF/views/layout/head.jspf" %>
</head>
<body>
<div class="ag-app">
    <%@ include file="/WEB-INF/views/layout/sidebar-agent.jspf" %>

    <main class="ag-main">
        <h1>Renouveler le contrat
            <c:out value="${contrat.contractNumber}"/>
        </h1>

        <form method="post"
              action="${ctx}/agent/contrats/renouveler"
              class="ag-card">

            <input type="hidden" name="id" value="${contrat.id}">

            <p>
                Ancienne date de fin :
                <strong><c:out value="${contrat.endDate}"/></strong>
            </p>

            <div class="mb-3">
                <label for="newEndDate" class="form-label">
                    Nouvelle date de fin
                </label>

                <input type="date"
                       id="newEndDate"
                       name="newEndDate"
                       class="form-control"
                       min="${minimumDate}"
                       required>
            </div>

            <a href="${ctx}/agent/contrats"
               class="btn btn-outline-secondary">
                Annuler
            </a>

            <button type="submit" class="btn btn-primary">
                Renouveler le contrat
            </button>
        </form>
    </main>
</div>
</body>
</html>

