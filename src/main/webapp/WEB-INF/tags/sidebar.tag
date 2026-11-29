<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" required="false" type="java.lang.Number" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${sessionScope.userRole == 'AGENT'}">
        <jsp:include page="/WEB-INF/views/layout/sidebar-agent.jspf"/>
    </c:when>
    <c:when test="${sessionScope.userRole == 'ADMIN'}">
        <jsp:include page="/WEB-INF/views/layout/sidebar-admin.jspf"/>
    </c:when>

    <c:otherwise>
        <jsp:include page="/WEB-INF/views/layout/sidebar-client.jspf"/>
    </c:otherwise>
</c:choose>
