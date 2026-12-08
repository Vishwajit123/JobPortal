
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>JobPortal - Register</title>
</head>
<body>
    <h2>Create Your JobPortal Account</h2>

    <form action="register" method="post">
        <label>Full Name:</label>
        <input type="text" name="fullName" required>
        <br><br>

        <label>Email:</label>
        <input type="email" name="email" required>
        <br><br>

        <label>Password:</label>
        <input type="password" name="password" required minlength="8">
        <br><br>

        <label>Account Type:</label>
        <select name="role" required>
            <option value="JOB_SEEKER">Job Seeker</option>
            <option value="RECRUITER">Recruiter</option>
        </select>
        <br><br>

        <button type="submit">Register</button>
    </form>
</body>
</html>
