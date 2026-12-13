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
import com.Choix.util.ProfOptionDao;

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

	// Professeur de test, en attendant le login (2 = Rasoa Marie)
	private static final int PROF_ID = 2;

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



		// Test de variable
		Prof prof = new Prof();
		prof.setName("Rakoto Stella");
		prof.setListeMentions(new ArrayList<>(List.of(
				"MISA", "Physique", "Gestion", "Droit")));

		// LinkedHashMap garde l'ordre d'ajout : titre -> options de la liste
		Map<String, List<String>> listes = new LinkedHashMap<>();
		listes.put("Mention", prof.getListeMentions());
		listes.put("Niveau", List.of("L1", "L2", "L3"));
		listes.put("Semestre du bulletin", List.of("S1", "S2", "S3", "S4", "S5", "S6"));
		listes.put("Matière", List.of("Anglais", "Programmation", "Mathématiques", "Réseau"));

		request.setAttribute("prof", prof);
		request.setAttribute("listes", listes);
		request.getRequestDispatcher("boite_choix_test.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException 
	{
		doGet(request, response);
      
	  //récupération des choix du prof,puis retour des listes d'étudiants avec notes selon le choix dans le BDD 
	    String mention=request.getParameter("mention");
		String niveau=request.getParameter("niveau");
		String semestre=request.getParameter("semestre");
		String matiere=request.getParameter("matière ");

        //adapter la classe DBConnection selon la classe qui s'occupe de la connexion au BDD
		try (Connection connection = DBConnection.getConnection()) 
		{

   		 	ProfOptionDao donne = new ProfOptionDao(connection);
			List<Student> etudiants= donne.list_etudiant(mention, niveau, semestre, matiere);
			request.setAttribute("etudiants",etudiants);
			request.getRequestDispatcher("//chemin du jsp pour afficher la liste des étudiants ").forward(request,response);


		}
		catch (SQLException e) 
		{
    		throw new ServletException( "Erreur lors de la récupération des étudiants", e);
		}

	}
}