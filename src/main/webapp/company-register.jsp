
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    if (!"RECRUITER".equals(session.getAttribute("role"))) {
        response.sendError(
            jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN,
            "This page is available only to recruiters."
        );
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Register Company - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #f3f6fb;
            font-family: Arial, sans-serif;
            color: #1e293b;
        }

        .register-card {
            max-width: 680px;
            margin: 45px auto;
            padding: 32px;
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 16px;
            box-shadow: 0 4px 20px rgba(15, 23, 42, 0.06);
        }

        .register-title {
            color: #172554;
            font-weight: 700;
        }

        .register-subtitle {
            color: #64748b;
        }

        .form-label {
            font-weight: 600;
            color: #334155;
        }

        .form-control {
            padding: 11px 13px;
            border-color: #dbe2ec;
            border-radius: 9px;
        }

        .form-control:focus {
            border-color: #4169e1;
            box-shadow: 0 0 0 3px rgba(65, 105, 225, 0.12);
        }

        .btn-primary {
            background: #4169e1;
            border-color: #4169e1;
            padding: 12px;
            font-weight: 600;
        }

        .btn-primary:hover {
            background: #3155c9;
            border-color: #3155c9;
        }
    </style>
</head>

<body>

<div class="container">

    <div class="register-card">

        <h2 class="register-title">Register Your Company</h2>

        <p class="register-subtitle mb-4">
            Enter your company details to get started with JobPortal.
        </p>

        <form action="<%= request.getContextPath() %>/company/register"
              method="post">

            <div class="mb-3">
                <label for="companyName" class="form-label">
                    Company Name *
                </label>

                <input type="text"
                       id="companyName"
                       name="companyName"
                       class="form-control"
                       placeholder="Enter your company name"
                       maxlength="150"
                       required>
            </div>

            <div class="mb-3">
                <label for="website" class="form-label">
                    Company Website
                </label>

                <input type="url"
                       id="website"
                       name="website"
                       class="form-control"
                       placeholder="https://example.com"
                       maxlength="250">
            </div>

            <div class="mb-3">
                <label for="location" class="form-label">
                    Company Location *
                </label>

                <input type="text"
                       id="location"
                       name="location"
                       class="form-control"
                       placeholder="Pune, Maharashtra"
                       maxlength="150"
                       required>
            </div>

            <div class="mb-4">
                <label for="description" class="form-label">
                    Company Description
                </label>

                <textarea id="description"
                          name="description"
                          class="form-control"
                          rows="4"
                          placeholder="Describe your company and its work"></textarea>
            </div>

            <button type="submit" class="btn btn-primary w-100">
                Register Company
            </button>

            <a href="<%= request.getContextPath() %>/recruiter-dashboard.jsp"
               class="btn btn-outline-secondary w-100 mt-2">
                Back to Dashboard
            </a>

        </form>

    </div>

</div>

</body>
</html>
