<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Set, com.scorecalculator.model.Student" %>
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

  List<Student> students = (List<Student>) request.getAttribute("students");
  Set<Integer> invalid = (Set<Integer>) request.getAttribute("invalid");
  Integer enteredAttr = (Integer) request.getAttribute("entered");
  int entered = (enteredAttr == null) ? 0 : enteredAttr;
  String bannerKind = (String) request.getAttribute("bannerKind");
  String bannerText = (String) request.getAttribute("bannerText");
%>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8">
    <title>Accueil professeur - Saisie des notes</title>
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
      <h1>Saisie des notes d'examen</h1>
      <p>Choisissez la mention, le niveau, le semestre et la matière.</p>

      <form method="get" action="${pageContext.request.contextPath}/professor">
        <section class="dropdowns">
          <div class="dropdown">
            <label for="mentions">Mention</label>
            <select id="mentions" name="mentions">
              <% if (mentions != null) { for (String mention : mentions) { %>
              <option value="<%= escapeHtml(mention) %>"<%= mention.equals(selectedMention) ? " selected" : "" %>><%= escapeHtml(mention) %></option>
              <% } } %>
            </select>
          </div>
          <div class="dropdown">
            <label for="niveaux">Niveaux</label>
            <select id="niveaux" name="niveaux">
              <% if (niveaux != null) { for (String niveau : niveaux) { %>
              <option value="<%= escapeHtml(niveau) %>"<%= niveau.equals(selectedNiveau) ? " selected" : "" %>><%= escapeHtml(niveau) %></option>
              <% } } %>
            </select>
          </div>
          <div class="dropdown">
            <label for="semestre">Semestre</label>
            <select id="semestre" name="semestre">
              <% for (int i = 1; i <= 10; i++) { String semester = String.valueOf(i); %>
              <option value="<%= semester %>"<%= semester.equals(selectedSemester) ? " selected" : "" %>>S<%= semester %></option>
              <% } %>
            </select>
          </div>
          <div class="dropdown">
            <label for="matiere">Matiere</label>
            <select id="matiere" name="matiere">
              <% if (matieres != null) { for (String matiere : matieres) { %>
              <option value="<%= escapeHtml(matiere) %>"<%= matiere.equals(selectedMatiere) ? " selected" : "" %>><%= escapeHtml(matiere) %></option>
              <% } } %>
            </select>
          </div>
        </section>
        <button type="submit">Afficher</button>
      </form>

      <% if (students == null) { %>
        <p>Choisissez une sélection puis cliquez sur « Afficher » pour voir les étudiants.</p>
      <% } else { %>

      <section class="students">
        <h2><%= escapeHtml(selectedMatiere) %> · <%= escapeHtml(selectedMention) %> · <%= escapeHtml(selectedNiveau) %> · S<%= escapeHtml(selectedSemester) %></h2>
        <span><%= students.size() %> étudiant<%= students.size() > 1 ? "s" : "" %></span>

        <% if (bannerText != null) { %>
          <div role="status" class="message message-<%= escapeHtml(bannerKind) %>"><%= escapeHtml(bannerText) %></div>
        <% } %>

        <form method="post" action="${pageContext.request.contextPath}/professor">
          <input type="hidden" name="mentions" value="<%= escapeHtml(selectedMention) %>">
          <input type="hidden" name="niveaux"  value="<%= escapeHtml(selectedNiveau) %>">
          <input type="hidden" name="semestre" value="<%= escapeHtml(selectedSemester) %>">
          <input type="hidden" name="matiere"  value="<%= escapeHtml(selectedMatiere) %>">

          <table aria-label="Notes des étudiants">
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
              <% for (Student s : students) { boolean bad = invalid != null && invalid.contains(s.getId()); %>
              <tr>
                <td><%= s.getId() %></td>
                <td><%= escapeHtml(s.getName()) %></td>
                <td><%= escapeHtml(s.getMail()) %></td>
                <td><label><input type="checkbox" disabled<%= s.isValide() ? " checked" : "" %>> <%= s.isValide() ? "V" : "NV" %></label></td>
                <td>
                  <input type="text" name="note_<%= s.getId() %>" value="<%= escapeHtml(s.getValue()) %>"
                         inputmode="decimal" autocomplete="off" placeholder="–"
                         aria-label="Note de <%= escapeHtml(s.getName()) %>"<%= bad ? " aria-invalid=\"true\"" : "" %>>
                  <% if (bad) { %><span class="error">Entre 0 et 20, 2 décimales max.</span><% } %>
                </td>
              </tr>
              <% } %>
            </tbody>
          </table>

          <div class="table-footer">
            <span><%= entered %> note<%= entered > 1 ? "s" : "" %> saisie<%= entered > 1 ? "s" : "" %> sur <%= students.size() %></span>
            <button type="submit">Save</button>
          </div>
        </form>
      </section>

      <% } %>
    </main>
  </body>
</html>
