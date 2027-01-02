<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.calculator.model.Enseignement" %>
<%@ page import="java.util.stream.Collectors"%>
<%@ page import="com.calculator.model.Student" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%!
  private static String escapeHtml(String value) {
    if (value == null) {
      return "";
    }
    return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
  }
%>
<%
  List<Enseignement> enseignements = (List<Enseignement>) request.getAttribute("enseignements");
  if (enseignements == null) enseignements = java.util.Collections.emptyList();
  List<String> mentions = enseignements.stream().map(Enseignement::getMention).distinct().collect(Collectors.toList());
  String selectedMention = request.getParameter("mention");
  if (selectedMention == null || !mentions.contains(selectedMention)) selectedMention = mentions.isEmpty() ? "" : mentions.get(0);
  final String mentionForNiveaux = selectedMention;
  List<String> niveaux = enseignements.stream().filter(e -> mentionForNiveaux.equals(e.getMention())).map(Enseignement::getNiveau).distinct().collect(Collectors.toList());
  String selectedNiveau = request.getParameter("niveau");
  if (selectedNiveau == null || !niveaux.contains(selectedNiveau)) selectedNiveau = niveaux.isEmpty() ? "" : niveaux.get(0);
  final String niveauForMatieres = selectedNiveau;
  List<String> matieres = enseignements.stream().filter(e -> mentionForNiveaux.equals(e.getMention()) && niveauForMatieres.equals(e.getNiveau())).flatMap(e -> e.getSubject().stream()).distinct().collect(Collectors.toList());
  String selectedMatiere = request.getParameter("matiere");
  if (selectedMatiere == null || !matieres.contains(selectedMatiere)) selectedMatiere = matieres.isEmpty() ? "" : matieres.get(0);
  String selectedSemester = request.getParameter("semestre");
  if (selectedSemester == null) selectedSemester = "1";
  List<Student> students = (List<Student>) request.getAttribute("students");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8">
  <title>Accueil professeur - Saisie des notes</title>
  <link rel="stylesheet" href="<c:url value='/src/main/webapp/css/score-entry.css' />">
</head>
<body>

  <header>
    <section>
      <p>Résultats d'examens</p>
      <p>Université d'Antananarivo</p>
    </section>
    <section>
      <p>Rasoa Marie</p>
      <p>Professeur</p>
      <button type="button">Déconnexion</button>
    </section>
  </header>

  <main>
    <h1>Saisie des notes d'examen</h1>
    <p>Choisissez la mention, le niveau, le semestre et la matière. Seules vos affectations sont proposées.</p>

    <form method="get" action="scores">
      <section>
        <div>
          <label for="f-mention">Mention</label>
          <select id="f-mention" name="mention" onchange="this.form.submit()">
            <% for (String mention : mentions) { %>
            <option value="<%= escapeHtml(mention) %>"<%= mention.equals(selectedMention) ? " selected" : "" %>><%= escapeHtml(mention) %></option>
            <% } %>
          </select>
        </div>

        <div>
          <label for="f-niveau">Niveau</label>
          <select id="f-niveau" name="niveau" onchange="this.form.submit()">
            <% for (String niveau : niveaux) { %>
            <option value="<%= escapeHtml(niveau) %>"<%= niveau.equals(selectedNiveau) ? " selected" : "" %>><%= escapeHtml(niveau) %></option>
            <% } %>
          </select>
        </div>

        <div>
          <label for="f-semestre">Semestre</label>
          <select id="f-semestre" name="semestre" onchange="this.form.submit()">
            <% for (int i = 1; i <= 10; i++) { String semester = String.valueOf(i); %>
            <option value="<%= semester %>"<%= semester.equals(selectedSemester) ? " selected" : "" %>>S<%= semester %></option>
            <% } %>
          </select>
        </div>

        <div>
          <label for="f-matiere">Matière</label>
          <select id="f-matiere" name="matiere" onchange="this.form.submit()">
            <% for (String matiere : matieres) { %>
            <option value="<%= escapeHtml(matiere) %>"<%= matiere.equals(selectedMatiere) ? " selected" : "" %>><%= escapeHtml(matiere) %></option>
            <% } %>
          </select>
        </div>
      </section>

      <div id="assignment-data" hidden>
        <% for (Enseignement e : enseignements) { for (String matiere : e.getSubject()) { %>
        <span data-mention="<%= escapeHtml(e.getMention()) %>" data-niveau="<%= escapeHtml(e.getNiveau()) %>" data-matiere="<%= escapeHtml(matiere) %>"></span>
        <% } } %>
      </div>
    </form>

    <section>
      <h2>Anglais · Mention Informatique et Technologie · L1 · S1</h2>
      <p>8 étudiants</p>

      <form method="post" action="scores">
        <table border="1">
          <thead>
            <tr>
              <th>ID</th>
              <th>Nom</th>
              <th>E-mail</th>
              <th>Statut V/NV</th>
              <th>Note /20</th>
            </tr>
          </thead>
          <tbody>
            <% for(Student student: students) {%>
              <tr>
                <td><%= student.getId() %></td>
                <td><%= student.getName() %></td>
                <td><%= student.getEmail() %></td>
                <td><input type="checkbox"> NV</td>
                <td><input type="text" name="note_1" placeholder="–"></td>
              </tr>
            <%}%>
          </tbody>
        </table>

        <p>2 notes saisies sur 8</p>
        <button type="submit">Save</button>
      </form>
    </section>
  </main>
  <script>
    (() => {
      const rows = [...document.querySelectorAll('#assignment-data span')].map(el => el.dataset);
      const mention = document.getElementById('f-mention');
      const niveau = document.getElementById('f-niveau');
      const matiere = document.getElementById('f-matiere');
      const fill = (select, values, preferred) => {
        select.replaceChildren(...values.map(value => new Option(value, value)));
        if (values.includes(preferred)) select.value = preferred;
      };
      const updateNiveaux = (wantedNiveau, wantedMatiere) => {
        const filtered = rows.filter(r => r.mention === mention.value);
        const niveaux = [...new Set(filtered.map(r => r.niveau))];
        fill(niveau, niveaux, wantedNiveau);
        updateMatieres(wantedMatiere);
      };
      const updateMatieres = wanted => {
        const values = [...new Set(rows.filter(r => r.mention === mention.value && r.niveau === niveau.value).map(r => r.matiere))];
        fill(matiere, values, wanted);
      };
      mention.addEventListener('change', () => updateNiveaux('', ''));
      niveau.addEventListener('change', () => updateMatieres(''));
      updateNiveaux(niveau.value, matiere.value);
    })();
  </script>
</body>
</html>
