<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" required="false" type="java.util.Date" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${not empty value}"><fmt:formatDate value="${value}" pattern="dd/MM/yyyy"/></c:if>
