<%@ tag language="java" pageEncoding="UTF-8" body-content="scriptless" description="Gabarit commun de toutes les pages" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="app" tagdir="/WEB-INF/tags" %>
<%@ attribute name="title" required="true" description="Titre de la page (onglet du navigateur)" %>
<%@ attribute name="role" required="false" description="student, professor, admin ; vide sur les pages publiques" %>
<%@ attribute name="active" required="false" description="Lien du menu à mettre en évidence (ex : dashboard)" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${title}"/> · Score-Calculator</title>
  <link rel="stylesheet" href="${base}/assets/css/theme.css">
  <link rel="stylesheet" href="${base}/assets/css/layout.css">
  <link rel="stylesheet" href="${base}/assets/css/tables.css">
  <link rel="stylesheet" href="${base}/assets/css/forms.css">
</head>
<body>
  <a class="skip-link" href="#contenu">Aller au contenu</a>

  <app:navigation role="${role}" active="${active}"/>

  <main id="contenu" class="container">
    <%-- Affiche les messages "error", "success" et "warning" envoyés par la servlet --%>
    <app:alerts/>
    <jsp:doBody/>
  </main>

  <footer class="site-footer">
    <div class="container">Score-Calculator · Saisie, calcul et validation des notes</div>
  </footer>

  <script src="${base}/assets/js/app.js" defer></script>
  <script src="${base}/assets/js/TableFilter.js" defer></script>
</body>
</html>
