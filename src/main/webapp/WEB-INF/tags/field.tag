<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="value" required="false" %>
<%@ attribute name="error" required="false" %>
<%@ attribute name="type" required="false" %>
<%@ attribute name="required" required="false" type="java.lang.Boolean" %>
<%@ attribute name="autocomplete" required="false" %>
<%@ attribute name="maxlength" required="false" %>
<%@ attribute name="min" required="false" %>
<%@ attribute name="step" required="false" %>
<%@ attribute name="hint" required="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="ag-field">
    <label for="${id}"><c:out value="${label}"/></label>
    <input class="ag-input${not empty error ? ' is-invalid' : ''}" id="${id}" name="${name}"
           type="${empty type ? 'text' : type}" value="<c:out value='${value}'/>"
           <c:if test="${not empty autocomplete}">autocomplete="${autocomplete}"</c:if>
           <c:if test="${not empty maxlength}">maxlength="${maxlength}"</c:if>
           <c:if test="${not empty min}">min="${min}"</c:if>
           <c:if test="${not empty step}">step="${step}"</c:if>
           <c:if test="${required}">required</c:if>
           <c:if test="${not empty error}">aria-invalid="true" aria-describedby="${id}-err"</c:if>>
    <c:if test="${not empty hint}"><span class="ag-muted" id="${id}-hint"><c:out value="${hint}"/></span></c:if>
    <c:if test="${not empty error}"><span class="ag-error-text" id="${id}-err"><c:out value="${error}"/></span></c:if>
</div>
