
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>Available Jobs - JobPortal</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">

    <h2 class="mb-4">Available Jobs</h2>

    <div class="row g-4">

        <c:forEach var="job" items="${requestScope.jobs}">

            <div class="col-md-6 col-lg-4">
                <div class="card h-100 shadow-sm">
                    <div class="card-body">

                        <h5 class="card-title">
                            <c:out value="${job.title}"/>
                        </h5>

                        <p>
                            Location:
                            <c:out value="${job.location}"/>
                        </p>

                        <p>
                            Job Type:
                            <c:out value="${job.jobType}"/>
                        </p>

                        <p>
                            <c:out value="${job.description}"/>
                        </p>

                        <p>
                            Salary: ₹<c:out value="${job.salaryMin}"/>
                            - ₹<c:out value="${job.salaryMax}"/>
                        </p>

                        <span class="badge bg-success">
                            <c:out value="${job.status}"/>
                        </span>

                        <a href="${pageContext.request.contextPath}/apply?jobId=${job.jobId}"
                           class="btn btn-primary mt-3">
                            Apply Now
                        </a>

                    </div>
                </div>
            </div>

        </c:forEach>

    </div>

    <c:if test="${empty requestScope.jobs}">
        <p>No open jobs are currently available.</p>
    </c:if>

</div>

</body>
</html>
