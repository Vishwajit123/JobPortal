```jsp
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage My Jobs - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container py-5">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2>Manage My Jobs</h2>
            <p class="text-muted mb-0">
                View and manage jobs posted by your company.
            </p>
        </div>

        <div class="d-flex gap-2">
            <a href="${pageContext.request.contextPath}/post-job.jsp"
               class="btn btn-success">
                + Post New Job
            </a>

            <a href="${pageContext.request.contextPath}/recruiter-dashboard.jsp"
               class="btn btn-secondary">
                Dashboard
            </a>
        </div>
    </div>

    <c:if test="${param.updated == 'success'}">
        <div class="alert alert-success alert-dismissible fade show">
            Job details updated successfully!
            <button type="button" class="btn-close"
                    data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <c:if test="${param.updated == 'status'}">
        <div class="alert alert-success alert-dismissible fade show">
            Job status updated successfully!
            <button type="button" class="btn-close"
                    data-bs-dismiss="alert"></button>
        </div>
    </c:if>

    <c:if test="${param.error == 'update'}">
        <div class="alert alert-danger">
            Unable to update the job. Please check the details and try again.
        </div>
    </c:if>

    <c:choose>

        <c:when test="${empty requestScope.jobs}">
            <div class="alert alert-info">
                You have not posted any jobs yet.
            </div>
        </c:when>

        <c:otherwise>

            <div class="table-responsive bg-white rounded shadow-sm">
                <table class="table table-bordered table-hover align-middle mb-0">

                    <thead class="table-dark">
                    <tr>
                        <th>Job ID</th>
                        <th>Job Title</th>
                        <th>Location</th>
                        <th>Job Type</th>
                        <th>Salary Range (₹)</th>
                        <th>Posted Date</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="job" items="${requestScope.jobs}">
                        <tr>
                            <td>
                                <c:out value="${job.jobId}"/>
                            </td>

                            <td>
                                <c:out value="${job.title}"/>
                            </td>

                            <td>
                                <c:out value="${job.location}"/>
                            </td>

                            <td>
                                <c:out value="${job.jobType}"/>
                            </td>

                            <td>
                                ₹<c:out value="${job.salaryMin}"/>
                                -
                                ₹<c:out value="${job.salaryMax}"/>
                            </td>

                            <td>
                                <c:out value="${job.postedAt}"/>
                            </td>

                            <td>
                                <c:choose>
                                    <c:when test="${job.status == 'OPEN'}">
                                        <span class="badge bg-success">OPEN</span>
                                    </c:when>

                                    <c:when test="${job.status == 'CLOSED'}">
                                        <span class="badge bg-secondary">CLOSED</span>
                                    </c:when>

                                    <c:otherwise>
                                        <span class="badge bg-warning text-dark">
                                            <c:out value="${job.status}"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <div class="d-flex flex-wrap gap-2">

                                    <a href="${pageContext.request.contextPath}/edit-job?id=${job.jobId}"
                                       class="btn btn-primary btn-sm">
                                        Edit
                                    </a>

                                    <form action="${pageContext.request.contextPath}/update-job-status"
                                          method="post"
                                          onsubmit="return confirm('Are you sure you want to change this job status?');">

                                        <input type="hidden"
                                               name="jobId"
                                               value="${job.jobId}">

                                        <c:choose>
                                            <c:when test="${job.status == 'OPEN'}">
                                                <input type="hidden"
                                                       name="status"
                                                       value="CLOSED">

                                                <button type="submit"
                                                        class="btn btn-danger btn-sm">
                                                    Close Job
                                                </button>
                                            </c:when>

                                            <c:when test="${job.status == 'CLOSED'}">
                                                <input type="hidden"
                                                       name="status"
                                                       value="OPEN">

                                                <button type="submit"
                                                        class="btn btn-success btn-sm">
                                                    Reopen Job
                                                </button>
                                            </c:when>
                                        </c:choose>

                                    </form>

                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>

                </table>
            </div>

        </c:otherwise>

    </c:choose>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
```