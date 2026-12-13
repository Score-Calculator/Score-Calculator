<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.scorecalculator.servlet.ProfessorServlet.EtudiantNote" %>
<%@ page import="classe.Student" %>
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
	List<EtudiantNote> etudiants = (List<EtudiantNote>) request.getAttribute("etudiants");
	String saved = request.getParameter("saved");
%>
<!DOCTYPE html>
<html>
	<head>
		<meta charset="UTF-8">
		<link rel="stylesheet" href="${pageContext.request.contextPath}/css/professor.css">
		<title>Résultats d'examens - Professeur</title>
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
			<form method="get" action="${pageContext.request.contextPath}/professor" id="filtresForm">
				<section class="dropdowns">
					<div class="dropdown">
						<label for="mentions">Mention</label>
						<select id="mentions" name="mention" onchange="this.form.submit()">
							<% if (mentions != null) { for (String mention : mentions) { %>
							<option value="<%= escapeHtml(mention) %>"<%= mention.equals(selectedMention) ? " selected" : "" %>><%= escapeHtml(mention) %></option>
							<% } } %>
						</select>
					</div>
					<div class="dropdown">
						<label for="niveaux">Niveaux</label>
						<select id="niveaux" name="niveau" onchange="this.form.submit()">
							<% if (niveaux != null) { for (String niveau : niveaux) { %>
							<option value="<%= escapeHtml(niveau) %>"<%= niveau.equals(selectedNiveau) ? " selected" : "" %>><%= escapeHtml(niveau) %></option>
							<% } } %>
						</select>
					</div>
					<div class="dropdown">
						<label for="semestre">Semestre</label>
						<select id="semestre" name="semestre" onchange="this.form.submit()">
							<% for (int i = 1; i <= 10; i++) { String semester = String.valueOf(i); %>
							<option value="<%= semester %>"<%= semester.equals(selectedSemester) ? " selected" : "" %>>S<%= semester %></option>
							<% } %>
						</select>
					</div>
					<div class="dropdown">
						<label for="matiere">Matiere</label>
						<select id="matiere" name="matiere" onchange="this.form.submit()">
							<% if (matieres != null) { for (String matiere : matieres) { %>
							<option value="<%= escapeHtml(matiere) %>"<%= matiere.equals(selectedMatiere) ? " selected" : "" %>><%= escapeHtml(matiere) %></option>
							<% } } %>
						</select>
					</div>
				</section>
			</form>

			<% if (saved != null) { %>
			<p class="message-succes"><%= escapeHtml(saved) %> note(s) enregistrée(s).</p>
			<% } %>

			<%
				boolean peutSaisir = selectedMatiere != null && !selectedMatiere.isEmpty()
						&& selectedSemester != null && !selectedSemester.isEmpty();
			%>

			<% if (!peutSaisir) { %>
			<p class="message-info">Sélectionnez une matière et un semestre pour saisir les notes.</p>
			<% } else if (etudiants == null || etudiants.isEmpty()) { %>
			<p class="message-info">Aucun étudiant trouvé pour cette sélection.</p>
			<% } else { %>
			<form method="post" action="${pageContext.request.contextPath}/professor">
				<input type="hidden" name="matiere" value="<%= escapeHtml(selectedMatiere) %>">
				<input type="hidden" name="semestre" value="<%= escapeHtml(selectedSemester) %>">

				<section class="cards-grid">
					<% for (EtudiantNote en : etudiants) {
						Student etu = en.getEtudiant();
					%>
					<article class="etudiant-card">
						<h3 class="etudiant-nom"><%= escapeHtml(etu.getNom()) %></h3>
						<p class="etudiant-info"><span>ID :</span> <%= etu.getId() %></p>
						<p class="etudiant-info"><span>Email :</span> <%= escapeHtml(etu.getMail()) %></p>
						<p class="etudiant-info"><span>Mention :</span> <%= escapeHtml(etu.getMention()) %></p>
						<p class="etudiant-info"><span>Niveau :</span> <%= escapeHtml(etu.getNiveau()) %></p>
						<div class="etudiant-note">
							<label for="note_<%= etu.getId() %>">Note (/20)</label>
							<input type="number" step="0.01" min="0" max="20"
								id="note_<%= etu.getId() %>"
								name="note_<%= etu.getId() %>"
								value="<%= en.getNote() != null ? en.getNote() : "" %>">
						</div>
					</article>
					<% } %>
				</section>

				<div class="actions">
					<button type="submit" class="btn-enregistrer">Enregistrer les notes</button>
				</div>
			</form>
			<% } %>
		</main>
	</body>
</html>