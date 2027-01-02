<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, classe.Student" %>
<%!
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    Student student = (Student) request.getAttribute("student");
    List<Integer> semestres = (List<Integer>) request.getAttribute("semestres");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 700px; margin: 30px auto; padding: 0 15px; }
        dl { display: grid; grid-template-columns: auto 1fr; gap: 6px 14px; }
        dt { color: #5d6b7e; } dd { margin: 0; font-weight: bold; }
        select, button { font: inherit; padding: 8px; }
        button { background: #24406b; color: #fff; border: 0; border-radius: 6px; padding: 9px 16px; cursor: pointer; }
    </style>
</head>
<body>
    <h1>Tableau de bord</h1>

    <dl>
        <dt>Nom</dt><dd><%= esc(student.getName()) %></dd>
        <dt>Mail</dt><dd><%= esc(student.getMail()) %></dd>
        <dt>Mention</dt><dd><%= esc(student.getMention()) %></dd>
        <dt>Niveau</dt><dd>L<%= student.getNiveau() %></dd>
    </dl>

<% if (semestres == null || semestres.isEmpty()) { %>
    <p>Vous n'avez pas encore de notes enregistrées.</p>
<% } else { %>
    <form action="<%= ctx %>/student/results" method="get">
        <label for="semestre">Semestre :</label>
        <select name="semestre" id="semestre">
            <% for (Integer s : semestres) { %>
                <option value="<%= s %>">Semestre <%= s %></option>
            <% } %>
        </select>
        <button type="submit">Voir mes notes</button>
    </form>
<% } %>
</body>
</html>
