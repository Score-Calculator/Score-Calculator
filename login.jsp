<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>login</title>
	<link rel="stylesheet" href="/css/style.css">
</head>

<body>
  <main>
  	<img class="logo" alt="logo" src="/logo.png">
  	<h1>Nom du site</h1>
  	
  	<form action="loginServlet" method="post">
  	
  		<p class="erreur">${erreur}</p>
		<label for="id"> Registration number </label>
		<input name="id" type="text" placeholder="Registration number" required autofocus>
		
		<label>Password</label>
		<input name="password" type="password" required>
		
		<button type="submit" >Sign in</button>
  	</form>
  </main>
</body>
</html>