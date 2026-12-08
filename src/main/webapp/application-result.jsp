
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<!DOCTYPE html>
<html>
<head>
    <title>Application Result</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 600px;">
        <div class="card-body p-4 text-center">

            <h2>Job Application</h2>

            <p class="mt-3">${message}</p>

            <a href="${pageContext.request.contextPath}/jobs"
               class="btn btn-primary mt-3">
                Browse Jobs
            </a>

        </div>
    </div>
</div>

</body>
</html>
