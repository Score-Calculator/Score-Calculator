package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Importation des bibliothèques pour pouvoir accéder aux bases de données
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import classe.Prof;
import dao.ChoixDAO;

/**
 * Prépare les choix du professeur et les envoie à boite_choix_test.jsp
 */
@WebServlet("/Choix")
public class Choix extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Connexion à MySQL (à adapter à ta machine)
	private static final String URL = "jdbc:mysql://localhost:3306/Main";
	private static final String UTILISATEUR = "root";
	private static final String MOT_DE_PASSE = "changeMe";

	/* Bientot changer l'utilisation des variables statiques en l'utilisation de base de donnee*/
	
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {



		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("prof") == null) //si session non trouvé redirection vers login  
		{
        	response.sendRedirect(request.getContextPath() + "/login.jsp");
        	return;
        }		

		Prof prof = (Prof) session.getAttribute("prof"); // récupère les identifiants du prof de sa session 

		//interogation du BDD pour afficher la liste du choix pour remplacer les données simuler.



		try {
			Class.forName("com.mysql.cj.jdbc.Driver"); //Charger le pilote

			//Ouvrir la connexion
			try (Connection connexion = DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE)) {

				int id = prof.getId();

				prof.setListeMentions(lire(connexion, id, "SELECT DISTINCT mention FROM enseignement WHERE prof_id = ? ORDER BY mention"));
				List<String> niveaux = lire(connexion, id, "SELECT DISTINCT niveau FROM enseignement WHERE prof_id = ? ORDER BY niveau");
				List<String> matieres = lire(connexion, id, "SELECT DISTINCT matiere FROM enseignement WHERE prof_id = ? ORDER BY matiere");

				Map<String, List<String>> listes = new LinkedHashMap<>();
				listes.put("Mention", prof.getListeMentions());
				listes.put("Niveau", niveaux);
				listes.put("Semestre du bulletin", semestres(niveaux));
				listes.put("Matière", matieres);

				request.setAttribute("prof", prof);
				request.setAttribute("listes", listes);
			}
		} catch (ClassNotFoundException e) {
			throw new ServletException("Pilote MySQL absent de WEB-INF/lib", e);
		} catch (SQLException e) {
			throw new ServletException("Erreur avec la base de données", e);
		}

		request.getRequestDispatcher("boite_choix_test.jsp").forward(request, response);
	}

	// Exécute une requête et renvoie la première colonne sous forme de liste
	private ArrayList<String> lire(Connection connexion, int profId, String sql) throws SQLException {
		ArrayList<String> resultats = new ArrayList<>();

		try (PreparedStatement requete = connexion.prepareStatement(sql)) {
			requete.setInt(1, profId);

			try (ResultSet lignes = requete.executeQuery()) {
				while (lignes.next()) {
					resultats.add(lignes.getString(1));
				}
			}
		}
		return resultats;
	}

	//Assortir les semestres pour chaque niveau (ex: L1 = {S1, S2); L2 = {S3,S4}; etc)
	private List<String> semestres(List<String> niveaux) {
		List<String> tous = List.of("L1", "L2", "L3", "M1", "M2");
		List<String> resultats = new ArrayList<>();

		for (String niveau : niveaux) {
			int rang = tous.indexOf(niveau);
			if (rang >= 0) {
				resultats.add("S" + (2 * rang + 1));
				resultats.add("S" + (2 * rang + 2));
			}
		}
		return resultats;
	}

	
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException 
	{
		doGet(request, response);
      
	  //récupération des choix du prof,puis retour des listes d'étudiants avec notes selon le choix dans le BDD 

	}
}
