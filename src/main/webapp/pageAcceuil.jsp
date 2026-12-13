<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Accueil professeur - Saisie des notes</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

  <!-- En-tête -->
  <header class="header">
    <div class="container header-content">
      <div class="brand">
        <span class="brand-title">Résultats d'examens</span>
        <span class="brand-subtitle">Université d'Antananarivo</span>
      </div>

      <div class="user">
        <div class="user-info">
          <span class="user-name">Rasoa Marie</span>
          <span class="user-role">Professeur</span>
        </div>
        <button type="button" class="btn-logout">Déconnexion</button>
      </div>
    </div>
  </header>

  <!-- Contenu -->
  <main class="container main">

    <div class="page-header">
      <h1>Saisie des notes d'examen</h1>
      <p>Choisissez la mention, le niveau, le semestre et la matière. Seules vos affectations sont proposées.</p>
    </div>

    <section class="card filters">
      <div class="field field-mention">
        <label for="mention">Mention</label>
        <select id="mention" name="mention">
          <option selected>Mention Informatique et Technologie</option>
          <option>EGS</option>
          <option>Mention Droit</option>
        </select>
      </div>

      <div class="field">
        <label for="niveau">Niveau</label>
        <select id="niveau" name="niveau">
          <option selected>L1</option>
        </select>
      </div>

      <div class="field">
        <label for="semestre">Semestre</label>
        <select id="semestre" name="semestre">
          <option selected>S1</option>
          <option>S2</option>
        </select>
      </div>

      <div class="field field-matiere">
        <label for="matiere">Matière</label>
        <select id="matiere" name="matiere">
          <option selected>Anglais</option>
        </select>
      </div>
    </section>

  </main>

</body>
</html>
