<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="current" required="true" type="java.lang.Integer" %>
<%@ attribute name="totalPages" required="true" type="java.lang.Integer" %>
<%@ attribute name="total" required="false" type="java.lang.Integer" %>
<%@ attribute name="baseUrl" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${totalPages gt 1}">
    <nav class="ag-pagination" aria-label="Pagination">
        <span><c:out value="${total}"/> résultat(s)</span>
        <div class="ag-pagination__pages">
            <c:forEach begin="1" end="${totalPages}" var="page">
                <a class="ag-page-link ${page eq current ? 'is-current' : ''}"
                   href="${baseUrl}page=${page}" ${page eq current ? 'aria-current="page"' : ''}><c:out value="${page}"/></a>
            </c:forEach>
        </div>
    </nav>
</c:if>
