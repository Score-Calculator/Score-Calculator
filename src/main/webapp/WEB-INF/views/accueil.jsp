<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/header.jsp" />

<main class="wrap">
  <c:if test="${not empty erreur}">
    <p class="erreur"><c:out value="${erreur}"/></p>
  </c:if>

  <c:if test="${not empty student}">
    <h2 class="title">Bienvenue, <c:out value="${student.name}"/> !</h2>
    <p class="sub">Choisissez un semestre pour consulter vos notes ou télécharger votre relevé.</p>

    <section class="card info" aria-label="Informations académiques">
      <div><label>Mention</label><div class="v"><c:out value="${student.mention}"/></div></div>
      <div><label>Niveau</label><div class="v"><c:out value="${student.niveau}"/></div></div>
      <div><label>Adresse e-mail</label><div class="v"><c:out value="${student.mail}"/></div></div>
    </section>

    <section class="card choix" aria-label="Choix du semestre">
      <c:choose>
        <c:when test="${empty semestres}">
          <p class="vide">Aucune note disponible pour le moment.</p>
        </c:when>
        <c:otherwise>
          <form method="get" action="${pageContext.request.contextPath}/notes" style="display:contents">
            <div>
              <label for="semestre">Semestre</label>
              <select id="semestre" name="semestre">
                <c:forEach var="s" items="${semestres}">
                  <option value="${s}">S${s}</option>
                </c:forEach>
              </select>
            </div>
            <button class="btn primary inline" type="submit">Mes notes</button>
            <%-- formaction : le même menu alimente /notes et /releve, sans JavaScript --%>
            <button class="btn inline" type="submit"
                    formaction="${pageContext.request.contextPath}/releve">
              Télécharger mon relevé
            </button>
          </form>
        </c:otherwise>
      </c:choose>
    </section>
  </c:if>
</main>

<jsp:include page="/WEB-INF/views/footer.jsp" />
