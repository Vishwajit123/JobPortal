
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>My Applications - JobPortal</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">

    <h2 class="mb-4">My Applications</h2>

    <c:choose>
        <c:when test="${empty applications}">
            <div class="alert alert-info">
                You have not applied for any jobs yet.
            </div>
        </c:when>

        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered table-striped bg-white">
                    <thead class="table-dark">
                    <tr>
                        <th>Job Title</th>
                        <th>Company</th>
                        <th>Location</th>
                        <th>Applied Date</th>
                        <th>Status</th>
                    </tr>
                    </thead>

                    <tbody>
                    <c:forEach var="app" items="${applications}">
                        <tr>
                            <td><c:out value="${app.jobTitle}"/></td>
                            <td><c:out value="${app.companyName}"/></td>
                            <td><c:out value="${app.location}"/></td>
                            <td><c:out value="${app.appliedAt}"/></td>
                         <td>
                             <c:choose>
                                 <c:when test="${app.status == 'SHORTLISTED'}">
                                     <span class="badge bg-success">SHORTLISTED</span>
                                 </c:when>

                                 <c:when test="${app.status == 'REJECTED'}">
                                     <span class="badge bg-danger">REJECTED</span>
                                 </c:when>

                                 <c:when test="${app.status == 'HIRED'}">
                                     <span class="badge bg-primary">HIRED</span>
                                 </c:when>

                                 <c:otherwise>
                                     <span class="badge bg-warning text-dark">
                                         <c:out value="${app.status}"/>
                                     </span>
                                 </c:otherwise>
                             </c:choose>
                         </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>

    <a href="${pageContext.request.contextPath}/jobs"
       class="btn btn-primary">
        Browse More Jobs
    </a>

</div>

</body>
</html>
