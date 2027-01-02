//Stella


package com.calculator.model;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.calculator.model.Login;
import com.calculator.dao.*;
import com.calculator.dao.jdbc.*;

@WebServlet("/loginServlet")
public class LoginServlet extends HttpServlet {
    public LoginServlet() {
        super();
    }
    protected void doGet( HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward (request, response);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Login pLogin= new Login();
        pLogin.setId(request.getParameter("id"));
        pLogin.setPassword(request.getParameter("password"));

        String verification= verifyUser(pLogin);

        if (verification.equals("loginEmpty")) {
            request.setAttribute("error", "Please, enter your ID and password");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
        else if ((verification.equals("IDnotFound") || (verification.equals("errorPassword")) {
            request.setAttribute("error", "Please, verify your ID and your password");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
        else if ((verification == "Prof") || (verification == "Student")) { 
            Login pActual = pLogin;
            request.getSession().setAttribute("pActual",pActual);
            if (verification == "Prof") {
                request.getRequestDispatcher("Prof.jsp").forward(request, response);
                return;
            }
            else if (verification == "Student") {
                request.getRequestDispatcher("Student.jsp").forward(request, response);
                return;
            }
        }

    }
    private String verifyUser(Login pLogin) {
        if (pLogin.getId() == null || pLogin.getPassword() == null || pLogin.getId().trim().isEmpty())
            return "loginEmpty";
        
        LoginDao db= new LoginDaoJdbc();
        String IDsPassword = db.findById(pLogin.getId()).get().getPassword();
            /* fonction mirecherche anle ID any am database a,teteziny tsirairay, de raha hitany de retourner password
                fa raha tsy hitany de retourner "IDnotFound" */

        if (IDsPassword==null)
            return "IDnotFound";
        else {
                if (pLogin.getPassword().equals(IDsPassword))
                    return "errorPassword";
                else
                	return "verified";
            }
            
        }
    }
        
}