<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" description="Messages d'erreur, de succès et d'avertissement" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Lit les attributs de requête "error", "success" et "warning" (texte simple, échappé par c:out) --%>
<c:if test="${not empty error}">
  <div class="alert alert--error" role="alert"><c:out value="${error}"/></div>
</c:if>
<c:if test="${not empty warning}">
  <div class="alert alert--warning" role="status"><c:out value="${warning}"/></div>
</c:if>
<c:if test="${not empty success}">
  <div class="alert alert--success" role="status"><c:out value="${success}"/></div>
</c:if>
