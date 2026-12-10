<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Résultats d’examens</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header>
  <div class="wrap">
    <div class="brand">
      <h1>Résultats d’examens</h1>
      <span>Université d’Antananarivo</span>
    </div>
    <div class="user">
      <div class="who">
        <%-- ${student} : trouvé automatiquement dans la requête, sinon dans la session --%>
        <b><c:out value="${empty student ? 'Étudiant(e)' : student.name}"/></b>
        <span>Étudiant(e)</span>
      </div>
      <%-- /logout : à aligner avec la personne qui gère l'authentification --%>
      <a class="btn" href="${pageContext.request.contextPath}/logout">Déconnexion</a>
    </div>
  </div>
</header>
