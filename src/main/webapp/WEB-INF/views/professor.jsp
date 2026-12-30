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
<html>
<head>
    <link rel="stylesheet" href="<c:url value='/src/main/webapp/css/score-entry.css' />">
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
</main>
</body>
</html>