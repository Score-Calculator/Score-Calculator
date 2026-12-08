<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map, java.util.List" %>
<%
    Map<String, List<String>> listes =
            (Map<String, List<String>>) request.getAttribute("listes");

    if (listes == null) {
        response.sendRedirect("Choix");
        return;
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Choix du professeur</title>
    <style>
        body { font-family: sans-serif; background: rgb(200,230,200); padding-left: 2%; padding-right: 5%; }
        .boite { width: 100%; background: white; padding: 20px; border-radius: 20px; box-shadow: 0 2px 10px rgba(0,0,0,.1); }
        h1 { font-size: 16px; text-align: center; }
        th { width: 10%; }
        select { width: 100%; padding: 10px; font-size: 16px; background: white; border: 1px solid rgb(100,100,150); border-radius: 8px; }
    </style>
</head>
<body>
    <div class="boite">
        <h1>Selection Choix de ${prof.name}</h1>
        	<table>
	        	<tr>
			        <% for (Map.Entry<String, List<String>> liste : listes.entrySet()) { %>
			            <th><%= liste.getKey() %></th>
			        <% } %>
			    </tr>
			    <tr>
			        <% for (Map.Entry<String, List<String>> liste : listes.entrySet()) { %>
			        <td>
			            <select aria-label="<%= liste.getKey() %>">
			                <% for (String option : liste.getValue()) { %>
			                    <option><%= option %></option>
			                <% } %>
			            </select>
			        </td>
			        <% } %>
			    </tr>
		    </table>
    </div>
</body>
</html>
