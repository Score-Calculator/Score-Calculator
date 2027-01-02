<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="app" tagdir="/WEB-INF/tags" %>

<%-- layout.tag : voir module-b-commun. Les messages "error" envoyés par le servlet
     s'affichent tout seuls en haut de la page. --%>
<app:layout title="Mes matières" role="professor" active="dashboard">

  <h1>Mes matières</h1>


  <c:choose>
    <c:when test="${empty subjects}">
      <p>Aucune matière ne vous est attribuée pour le moment.</p>
    </c:when>
    <c:otherwise>
      <table class="table">
        <thead>
          <tr>
            <th>Matière</th>
            <th>Parcours</th>
            <th>Niveau</th>
            <th>Semestre</th>
            <th>Année</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach var="s" items="${subjects}">
            <tr>
              <td><c:out value="${s.subjectCode}"/> — <c:out value="${s.subjectName}"/></td>
              <td><c:out value="${s.parcoursName}"/></td>
              <td><c:out value="${s.levelCode}"/></td>
              <td>S<c:out value="${s.semesterNumber}"/></td>
              <td><c:out value="${s.yearLabel}"/></td>
              <td>
                <%-- /professor/sheets est la page du module D : confirmer le nom du paramètre --%>
                <a href="${pageContext.request.contextPath}/professor/sheets?subjectId=${s.subjectId}">Saisir les notes</a>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>

  <p><a href="${pageContext.request.contextPath}/professor/students">Voir mes étudiants</a></p>

</app:layout>
