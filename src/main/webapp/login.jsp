
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>JobPortal - Login</title>
</head>
<body>
    <h2>Login to JobPortal</h2>

    <%
        String error = request.getParameter("error");
        if ("1".equals(error)) {
    %>
        <p style="color:red;">Invalid email or password.</p>
    <%
        }
        if ("1".equals(request.getParameter("registered"))) {
    %>
        <p style="color:green;">Registration successful. Please log in.</p>
    <%
        }
    %>

      <% if ("inactive".equals(request.getParameter("error"))) { %>
            <p class="text-danger">
                Your account has been deactivated.
                Please contact the administrator.
            </p>
        <% } %>

    <form action="login" method="post">
        <label>Email:</label>
        <input type="email" name="email" required>
        <br><br>

        <label>Password:</label>
        <input type="password" name="password" required>
        <br><br>

        <button type="submit">Login</button>
    </form>

    <p>Don't have an account?
        <a href="register.jsp">Register here</a>
    </p>
</body>
</html>
