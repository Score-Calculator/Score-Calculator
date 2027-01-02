<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, classe.Student, com.calculator.model.Notes" %>
<%!
    // Protège l'affichage contre l'injection de code HTML
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    // Nombre à 2 décimales (ex : 14,50), ou un tiret s'il n'y a pas de note
    private String fmt(Double d) {
        return (d == null) ? "—" : String.format(Locale.FRANCE, "%.2f", d);
    }

    // Une ligne du tableau : matière + note (en rouge si < 10)
    private String ligne(String matiere, Double note) {
        String classe = (note != null && note < 10) ? "num faible" : "num";
        return "<tr><td>" + esc(matiere) + "</td><td class=\"" + classe + "\">" + fmt(note) + "</td></tr>";
    }
%>
<%
    Student student = (Student) request.getAttribute("student");
    List<Integer> semestres = (List<Integer>) request.getAttribute("semestres");
    Integer semestreChoisi = (Integer) request.getAttribute("semestreChoisi");
    Notes notes = (Notes) request.getAttribute("notes");
    Double moyenne = (Double) request.getAttribute("moyenne");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes notes</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 800px; margin: 30px auto; padding: 0 15px; }
        table { width: 100%; border-collapse: collapse; margin-top: 15px; }
        th, td { padding: 8px 10px; border-bottom: 1px solid #ccc; text-align: left; }
        th.num, td.num { text-align: right; }
        .faible { color: #b3261e; font-weight: bold; }
        .moyenne { margin-top: 20px; font-size: 1.2em; }
        .btn { display: inline-block; margin: 20px 10px 0 0; padding: 10px 16px;
               background: #24406b; color: #fff; text-decoration: none; border-radius: 6px; }
        .btn.clair { background: #e3e8ef; color: #1a2330; }
        select { font: inherit; padding: 6px; }
    </style>
</head>
<body>
    <h1>Mes notes</h1>
    <p>
        <strong><%= esc(student.getName()) %></strong><br>
        Mention : <%= esc(student.getMention()) %> | Niveau : L<%= student.getNiveau() %>
    </p>

<% if (semestres == null || semestres.isEmpty()) { %>

    <p>Vous n'avez pas encore de notes enregistrées.</p>

<% } else { %>

    <form action="<%= ctx %>/student/results" method="get">
        <label for="semestre">Semestre :</label>
        <select name="semestre" id="semestre" onchange="this.form.submit()">
            <% for (Integer s : semestres) { %>
                <option value="<%= s %>" <%= s.equals(semestreChoisi) ? "selected" : "" %>>Semestre <%= s %></option>
            <% } %>
        </select>
        <noscript><button type="submit">Afficher</button></noscript>
    </form>

    <table>
        <thead>
            <tr><th>Matière</th><th class="num">Note /20</th></tr>
        </thead>
        <tbody>
            <%= ligne("Probabilités", notes.getProbabilite()) %>
            <%= ligne("Programmation", notes.getProgrammation()) %>
            <%= ligne("Réseau", notes.getReseau()) %>
            <%= ligne("Administration système", notes.getAdminSys()) %>
        </tbody>
    </table>

    <p class="moyenne">
        <% if (moyenne != null) { %>
            Moyenne du semestre : <strong><%= fmt(moyenne) %> / 20</strong>
        <% } else { %>
            Moyenne pas encore disponible.
        <% } %>
    </p>

    <a class="btn clair" href="<%= ctx %>/student/dashboard">Retour au tableau de bord</a>
    <%-- À adapter : l'URL de la servlet PDF du membre 2 --%>
    <a class="btn" href="<%= ctx %>/student/releve?semestre=<%= semestreChoisi %>">Télécharger le relevé PDF</a>

<% } %>
</body>
</html>
