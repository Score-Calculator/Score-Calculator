<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<html>
  <head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/professor.css">
  </head>
  
  <body>
    <header>
      <section class="left-section">
        <p>Résultats d'examens</p>
        <p>Université d'Antananarivo</p>
      </section>
      <section class="right-section">
        <div>
          <p>RoseMary</p>
          <p>Professeur</p>
        </div>
        <button>Deconnexion</button>
      </section>
    </header>
    <main>
      <form action="data">
      <section class="dropdowns">
        <div class="dropdown">
          <label for="mentions">Mention</label>
          <select id="mentions" name="mentions">
            <option value="MIT">Mention Informatique et Technologie</option>
            <option value="EGS">EGS</option>
            <option value="Droit">Droit</option>
          </select>
        </div>
        <div class="dropdown">
          <label for="niveaux">Niveaux</label>
          <select id="niveaux" name="niveaux">
            <option value="L1">L1</option>
            <option value="L2">L2</option>
            <option value="L3">L3</option>
            <option value="M1">M1</option>
            <option value="M2">M2</option>
          </select>
        </div>
        <div class="dropdown">
          <label for="semestre">Semestre</label>
          <select id="semestre" name="semestre">
            <option value="1">S1</option>
            <option value="2">S2</option>
          </select>
        </div>
        <div class="dropdown">
          <label for="matiere">Matiere</label>
          <select id="matiere" name="matiere">
            <option value="informatique">Informatique</option>
            <option value="analyse">Analyse</option>
            <option value="probabilite">Probabilité</option>
          </select>
        </div>
      </section>
        <input type="submit" value="Save">
      </form>
    </main>
  </body>
</html>
