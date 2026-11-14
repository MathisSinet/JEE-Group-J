<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="name" required="true" %>
<%@ attribute name="label" required="true" %>
<%@ attribute name="error" required="false" %>
<%@ attribute name="required" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<div class="ag-field">
    <label for="${id}"><c:out value="${label}"/></label>
    <select class="ag-select${not empty error ? ' is-invalid' : ''}" id="${id}" name="${name}"
            <c:if test="${required}">required</c:if>
            <c:if test="${not empty error}">aria-invalid="true" aria-describedby="${id}-err"</c:if>>
        <jsp:doBody/>
    </select>
    <c:if test="${not empty error}"><span class="ag-error-text" id="${id}-err"><c:out value="${error}"/></span></c:if>
</div>
