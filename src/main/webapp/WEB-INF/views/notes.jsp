<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Locale, classe.Student, model.Note" %>
<%!
    // Protège l'affichage contre l'injection de code HTML (remplace <c:out>)
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }

    // Affiche un nombre avec 2 décimales (ex : 14,50)
    private String fmt(double d) {
        return String.format(Locale.FRANCE, "%.2f", d);
    }
%>
<%
    // Données envoyées par NotesServlet
    Student student = (Student) request.getAttribute("student");
    List<Integer> semestres = (List<Integer>) request.getAttribute("semestres");
    Integer semestreChoisi = (Integer) request.getAttribute("semestreChoisi");
    List<Note> notes = (List<Note>) request.getAttribute("notes");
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
        .btn { display: inline-block; margin-top: 20px; padding: 10px 16px;
               background: #24406b; color: #fff; text-decoration: none; border-radius: 6px; }
    </style>
</head>
<body>

    <!-- Informations de l'étudiant (viennent de l'objet Student) -->
    <h1>Mes notes</h1>
    <p>
        <% if (student != null) { %>

    <strong><%= esc(student.getName()) %></strong><br>

    Mention : <%= esc(student.getMention()) %> |
    Niveau : L<%= student.getNiveau() %>

<% } else { %>

    <p>Aucune information sur l'étudiant n'a été trouvée.</p>

<% } %>
    </p>

<% if (semestres == null || semestres.isEmpty()) { %>

    <!-- Cas 1 : l'étudiant n'a aucune note -->
    <p>Vous n'avez pas encore de notes enregistrées.</p>

<% } else { %>

    <!-- Choix du semestre -->
    <form action="<%= ctx %>/notes" method="get">
        <label for="semestre">Semestre :</label>
        <select name="semestre" id="semestre" onchange="this.form.submit()">
            <% for (Integer s : semestres) { %>
                <option value="<%= s %>" <%= s.equals(semestreChoisi) ? "selected" : "" %>>Semestre <%= s %></option>
            <% } %>
        </select>
        <noscript><button type="submit">Afficher</button></noscript>
    </form>

    <!-- Tableau des notes -->
    <table>
        <thead>
            <tr>
                <th>Matière</th>
                <th class="num">Note /20</th>
            </tr>
        </thead>
        <tbody>
        <% if (notes == null || notes.isEmpty()) { %>
            <tr><td colspan="2">Aucune note pour ce semestre.</td></tr>
        <% } else {
               for (Note n : notes) { %>
            <tr>
                <td><%= esc(n.getMatiere()) %></td>
                <td class="num <%= n.getValue() < 10 ? "faible" : "" %>"><%= fmt(n.getValue()) %></td>
            </tr>
        <%     }
           } %>
        </tbody>
    </table>

    <!-- Moyenne (récupérée dans la base, null si pas encore disponible) -->
    <p class="moyenne">
        <% if (moyenne != null) { %>
            Moyenne du semestre : <strong><%= fmt(moyenne) %> / 20</strong>
        <% } else { %>
            Moyenne pas encore disponible.
        <% } %>
    </p>

    <!-- Lien vers le relevé PDF (partie du membre 3) -->
    <a class="btn" href="<%= ctx %>/releve?semestre=<%= semestreChoisi %>">Télécharger le relevé PDF</a>

<% } %>

</body>
</html>