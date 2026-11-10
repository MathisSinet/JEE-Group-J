<%@ tag pageEncoding="UTF-8" %>
<%@ attribute name="value" required="false" type="java.lang.Number" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="fr_FR"/>
<c:if test="${not empty value}"><fmt:formatNumber value="${value}" type="currency" currencyCode="EUR"/></c:if>
