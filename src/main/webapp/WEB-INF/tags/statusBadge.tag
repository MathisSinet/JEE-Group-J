<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<span class="ag-badge ag-badge--${value}"><c:out value="${value}"/></span>
