<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" description="Bandeau et menu selon le rôle" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="role" required="false" %>
<%@ attribute name="active" required="false" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<header class="site-header">
  <div class="site-header__inner">
    <a class="brand" href="${base}/"><span class="brand__mark" aria-hidden="true">SC</span>Score-Calculator</a>

    <c:if test="${not empty role}">
      <button type="button" class="nav-toggle" data-nav-toggle aria-expanded="false" aria-controls="menu-principal">Menu</button>

      <nav id="menu-principal" class="site-nav" aria-label="Navigation principale">
        <c:choose>
          <c:when test="${role == 'student'}">
            <a class="nav-link${active == 'dashboard' ? ' is-active' : ''}"${active == 'dashboard' ? ' aria-current="page"' : ''} href="${base}/student/dashboard">Accueil</a>
            <a class="nav-link${active == 'results' ? ' is-active' : ''}"${active == 'results' ? ' aria-current="page"' : ''} href="${base}/student/results">Mes résultats</a>
          </c:when>
          <c:when test="${role == 'professor'}">
            <a class="nav-link${active == 'dashboard' ? ' is-active' : ''}"${active == 'dashboard' ? ' aria-current="page"' : ''} href="${base}/professor/dashboard">Mes matières</a>
            <a class="nav-link${active == 'sheets' ? ' is-active' : ''}"${active == 'sheets' ? ' aria-current="page"' : ''} href="${base}/professor/sheets">Feuilles de notes</a>
            <a class="nav-link${active == 'roster' ? ' is-active' : ''}"${active == 'roster' ? ' aria-current="page"' : ''} href="${base}/professor/students">Mes étudiants</a>
          </c:when>
          <c:when test="${role == 'admin'}">
            <a class="nav-link${active == 'registrations' ? ' is-active' : ''}"${active == 'registrations' ? ' aria-current="page"' : ''} href="${base}/admin/registrations">Inscriptions</a>
          </c:when>
        </c:choose>
        <a class="nav-link nav-link--logout" href="${base}/auth/logout">Déconnexion</a>
      </nav>
    </c:if>
  </div>
</header>
