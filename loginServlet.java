package com.loginServlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Servlet implementation class loginServlet
 */
@WebServlet("/loginServlet")
public class loginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    /**
     * @see HttpServlet#HttpServlet()
     */
    public loginServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		request.getRequestDispatcher("/login.jsp").forward(request, response);
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// TODO Auto-generated method stub
		String id = request.getParameter("id");
		String p = request.getParameter("password");
		
		if (verifyuser(profTable.id, profTable.password, id, p) {
		    request.getSession().setAttribute("user", id);
		    response.sendRedirect(request.getContextPath() + "/affichageprof.jsp");
		    return;
		}
		if (identifiantsValides(studentTable.id, studentTable.password, id, p)) {
		    request.getSession().setAttribute("user", id);
		    response.sendRedirect(request.getContextPath() + "/affichage-student.jsp");
		    return; 
		}
		request.setAttribute("erreur", "Identifiants incorrects");
		request.getRequestDispatcher("/login.jsp").forward(request, response);
		
	}
		private boolean verifyuser(String[] users, String[] passwords, String id, String p) {
			if (id == null || p == null) return false;
		    for (int i = 0; i < users.length; i++) {
		        if (users[i].equals(id) && passwords[i].equals(p)) {
		            return true;
		        }
		    }
		    return false;
		}
	}
	
	

}
