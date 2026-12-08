
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>View Applicants - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<c:if test="${param.updated == 'success'}">
    <div class="alert alert-success">
        Application status updated successfully!
    </div>
</c:if>
<body class="bg-light">

<div class="container py-5">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2>Applicants</h2>
            <p class="text-muted mb-0">
                Review applications submitted for your company's jobs.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/recruiter-dashboard.jsp"
           class="btn btn-secondary">
            Back to Dashboard
        </a>
    </div>

    <c:choose>

        <c:when test="${empty requestScope.applicants}">
            <div class="alert alert-info">
                No applicants have applied to your jobs yet.
            </div>
        </c:when>

        <c:otherwise>

            <div class="table-responsive bg-white rounded shadow-sm">
                <table class="table table-bordered table-hover align-middle mb-0">

                    <thead class="table-dark">
                    <tr>
                        <th>Application ID</th>
                        <th>Applicant Name</th>
                        <th>Email</th>
                        <th>Job Title</th>
                        <th>Cover Letter</th>
                        <th>Applied Date</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="applicant"
                               items="${requestScope.applicants}">

                        <tr>
                            <td>
                                <c:out value="${applicant.applicationId}"/>
                            </td>

                            <td>
                                <c:out value="${applicant.applicantName}"/>
                            </td>

                            <td>
                                <c:out value="${applicant.email}"/>
                            </td>

                            <td>
                                <c:out value="${applicant.jobTitle}"/>
                            </td>

                            <td style="min-width: 250px; max-width: 350px;">
                                <c:choose>
                                    <c:when test="${empty applicant.coverLetter}">
                                        <span class="text-muted">No cover letter</span>
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${applicant.coverLetter}"/>
                                    </c:otherwise>
                                </c:choose>
                            </td>

                            <td>
                                <c:out value="${applicant.appliedAt}"/>
                            </td>


<td>
    <span class="badge bg-primary">
        <c:out value="${applicant.status}"/>
    </span>
</td>

<td style="min-width: 200px;">
    <form action="${pageContext.request.contextPath}/update-application-status"
          method="post">

        <input type="hidden"
               name="applicationId"
               value="${applicant.applicationId}">

        <select name="status"
                class="form-select form-select-sm mb-2"
                required>

            <option value="SHORTLISTED"
                ${applicant.status == 'SHORTLISTED' ? 'selected' : ''}>
                Shortlisted
            </option>

            <option value="REJECTED"
                ${applicant.status == 'REJECTED' ? 'selected' : ''}>
                Rejected
            </option>

            <option value="HIRED"
                ${applicant.status == 'HIRED' ? 'selected' : ''}>
                Hired
            </option>

        </select>

        <button type="submit" class="btn btn-primary btn-sm">
            Update Status
        </button>

    </form>
</td>

                        </tr>

                    </c:forEach>
                    </tbody>

                </table>
            </div>

        </c:otherwise>

    </c:choose>

</div>

</body>
</html>
