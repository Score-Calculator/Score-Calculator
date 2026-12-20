<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>login</title>
	<link rel="stylesheet" href="./css/loginstyle.css">
</head>

<body>
  <main>
  	<img class="logo" alt="logo" src="../image/logo.png">
  	<h1>Login</h1>
  	
  	<form action="loginServlet" method="post">
  	
  		<p class="error">${error}</p>
		<label for="id"> User ID </label>
		<input name="id" type="text" placeholder="User ID" required autofocus>
		
		<label>Password</label>
		<input name="password" type="password" placeholder="password" required>
		
		<button type="submit" >Sign in</button>
  	</form>
  </main>
</body>
</html>
