
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<!DOCTYPE html>
<html>
<head>
    <title>Apply for Job - JobPortal</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 650px;">
        <div class="card-body p-4">

            <h2 class="mb-3">Apply for Job</h2>

            <h4>${job.title}</h4>

            <p>Location: ${job.location}</p>
            <p>Job Type: ${job.jobType}</p>
            <p>${job.description}</p>

            <hr>

            <form action="${pageContext.request.contextPath}/submit-application"
                  method="post">

                <input type="hidden"
                       name="jobId"
                       value="${job.jobId}">

                <div class="mb-3">
                    <label for="coverLetter" class="form-label">
                        Cover Letter
                    </label>

                    <textarea id="coverLetter"
                              name="coverLetter"
                              class="form-control"
                              rows="6"
                              maxlength="5000"
                              required
                              placeholder="Explain why you are suitable for this job"></textarea>
                </div>

                <button type="submit" class="btn btn-primary">
                    Submit Application
                </button>

                <a href="${pageContext.request.contextPath}/jobs"
                   class="btn btn-secondary">
                    Cancel
                </a>

            </form>

        </div>
    </div>
</div>

</body>
</html>
