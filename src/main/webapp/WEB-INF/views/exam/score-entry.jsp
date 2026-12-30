<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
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
  List<String> mentions = (List<String>) request.getAttribute("mentions");
  List<String> niveaux = (List<String>) request.getAttribute("niveaux");
  List<String> matieres = (List<String>) request.getAttribute("matieres");
  String selectedMention = (String) request.getAttribute("mention");
  String selectedNiveau = (String) request.getAttribute("niveau");
  String selectedSemester = (String) request.getAttribute("semester");
  String selectedMatiere = (String) request.getAttribute("subject");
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

    <form method="get" action="professor/scores">
      <section>
        <div>
          <label for="f-mention">Mention</label>
          <select id="f-mention" name="mention">
            <% if (mentions != null) { for (String mention : mentions) { %>
            <option value="<%= escapeHtml(mention) %>"<%= mention.equals(selectedMention) ? " selected" : "" %>><%= escapeHtml(mention) %></option>
            <% } } %>
          </select>
        </div>

        <div>
          <label for="f-niveau">Niveau</label>
          <select id="f-niveau" name="niveau">
            <% if (niveaux != null) { for (String niveau : niveaux) { %>
            <option value="<%= escapeHtml(niveau) %>"<%= niveau.equals(selectedNiveau) ? " selected" : "" %>><%= escapeHtml(niveau) %></option>
            <% } } %>
          </select>
        </div>

        <div>
          <label for="f-semestre">Semestre</label>
          <select id="f-semestre" name="semestre">
            <% for (int i = 1; i <= 10; i++) { String semester = String.valueOf(i); %>
            <option value="<%= semester %>"<%= semester.equals(selectedSemester) ? " selected" : "" %>>S<%= semester %></option>
            <% } %>
          </select>
        </div>

        <div>
          <label for="f-matiere">Matière</label>
          <select id="f-matiere" name="matiere">
            <% if (matieres != null) { for (String matiere : matieres) { %>
            <option value="<%= escapeHtml(matiere) %>"<%= matiere.equals(selectedMatiere) ? " selected" : "" %>><%= escapeHtml(matiere) %></option>
            <% } } %>
          </select>
        </div>
      </section>

      <button type="submit">Afficher</button>
    </form>

    <section>
      <h2>Anglais · Mention Informatique et Technologie · L1 · S1</h2>
      <p>8 étudiants</p>

      <form method="post" action="professor/scores">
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
            <tr>
              <td>1</td>
              <td>Andrianina Fanja</td>
              <td>andrianina.fanja@example.com</td>
              <td><input type="checkbox" checked> V</td>
              <td><input type="text" name="note_1" value="12.00" placeholder="–"></td>
            </tr>
            <tr>
              <td>2</td>
              <td>Rabearison Tiana</td>
              <td>rabearison.tiana@example.com</td>
              <td><input type="checkbox" checked> V</td>
              <td><input type="text" name="note_2" value="14.00" placeholder="–"></td>
            </tr>
            <tr>
              <td>5</td>
              <td>Randrianarisoa Mialy</td>
              <td>randrianarisoa.mialy@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_5" placeholder="–"></td>
            </tr>
            <tr>
              <td>6</td>
              <td>Rakotomalala Haja</td>
              <td>rakotomalala.haja@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_6" placeholder="–"></td>
            </tr>
            <tr>
              <td>7</td>
              <td>Razanakoto Voahangy</td>
              <td>razanakoto.voahangy@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_7" placeholder="–"></td>
            </tr>
            <tr>
              <td>8</td>
              <td>Ratsimbazafy Nirina</td>
              <td>ratsimbazafy.nirina@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_8" placeholder="–"></td>
            </tr>
            <tr>
              <td>9</td>
              <td>Rasolofo Lova</td>
              <td>rasolofo.lova@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_9" placeholder="–"></td>
            </tr>
            <tr>
              <td>10</td>
              <td>Andriamasy Tahina</td>
              <td>andriamasy.tahina@example.com</td>
              <td><input type="checkbox"> NV</td>
              <td><input type="text" name="note_10" placeholder="–"></td>
            </tr>
          </tbody>
        </table>

        <p>2 notes saisies sur 8</p>
        <button type="submit">Save</button>
      </form>
    </section>
  </main>

</body>
</html>