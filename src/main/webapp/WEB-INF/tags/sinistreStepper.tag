<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="statut" required="true" %>
<%@ attribute name="dateDeclaration" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="steps" value="${['DÉCLARÉ','EN ANALYSE','ACCEPTÉ','INDEMNISÉ']}"/>
<ol class="ag-stepper" aria-label="Étapes du traitement du sinistre">
    <c:forEach items="${steps}" var="step" varStatus="loop">
        <li class="ag-step ${loop.first or (statut eq 'EN_ANALYSE' and loop.index le 1) or (statut eq 'ACCEPTE' and loop.index le 2) or (statut eq 'INDEMNISE' and loop.index le 3) ? 'is-done' : ''}">
            <span class="ag-step__dot"><c:out value="${loop.count}"/></span>
            <span class="ag-step__label"><c:out value="${step}"/></span>
        </li>
    </c:forEach>
</ol>
