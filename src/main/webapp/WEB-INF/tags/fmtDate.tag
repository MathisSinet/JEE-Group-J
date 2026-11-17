<%@ tag pageEncoding="UTF-8" import="java.time.format.DateTimeFormatter" %>
<%@ attribute name="value" required="false" type="java.lang.Object" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not empty value}">
    <c:choose>
        <c:when test="${value['class'].name eq 'java.time.LocalDate'}">
            ${value.format(DateTimeFormatter.ofPattern('dd/MM/yyyy'))}
        </c:when>
        <c:otherwise>
            <fmt:formatDate value="${value}" pattern="dd/MM/yyyy"/>
        </c:otherwise>
    </c:choose>
</c:if>