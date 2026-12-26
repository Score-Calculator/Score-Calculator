package com.loginServlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/loginServlet")
public class loginServlet extends HttpServlet {
    public loginServlet {
        super();
    }
    protected void doGet(HttpServlet HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward (request, response);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Personne pLogin;
        pLogin.id= request.getParameter("id");
        pLogin.password= request.getParameter("password");

        String verification= verifyUser(pLogin);

        if (verification == "loginEmpty") {
            request.setAttribute("error", "Please, enter your ID and password");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
        else if ((verification == "IDnotFound") || (verification == "errorPassword")) {
            request.setAttribute("error", "Please, verify your ID and your password");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
        else if ((verification == "Prof") || (verification == "Student")) { 
            Personne pActual = pLogin;
            request.getSession().setAttribute(pActual);
            if (verification == "Prof") {
                request.getRequestDipatcher("Prof.jsp").forward(request, response);
                return;
            }
            else if (verification == "Student") {
                request.getRequestDipatcher("Student.jsp").forward(request, response);
                return;
            }
        }

    }
    private String verifyUser(Personne pLogin) {
        if (pLogin.id == null || pLogin.password == null)
            return "loginEmpty";

        String IDsPassword = findById(pLogin.id).getPassword();
            /* fonction mirecherche anle ID any am database a,teteziny tsirairay, de raha hitany de retourner password
                fa raha tsy hitany de retourner "IDnotFound" */

        if (IDsPassword=="IDnotFound")
            return "IDnotFound";
        else {
            for (int i=0; i<pLogin.password; i++) {
                if (pLogin.password[i]!=IDsPassword[i])
                    return "errorPassword";
            }
            return "verified";
        }
    }
        
}