
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage Companies | JobPortal Admin</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #f4f7fb;
            font-family: Arial, sans-serif;
        }

        .navbar {
            background: #172554;
        }

        .navbar-brand {
            color: white;
            font-weight: bold;
        }

        .page-container {
            max-width: 1250px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .content-card {
            background: white;
            border-radius: 14px;
            padding: 25px;
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.06);
        }

        .table th {
            background: #eef2ff;
            white-space: nowrap;
        }

        .company-name {
            font-weight: bold;
            color: #172554;
        }

        .website-link {
            text-decoration: none;
            overflow-wrap: anywhere;
        }
    </style>
</head>

<body>

<nav class="navbar px-4 py-3">
    <a class="navbar-brand"
       href="${pageContext.request.contextPath}/admin-dashboard.jsp">
        JobPortal Admin
    </a>
</nav>

<div class="page-container">

    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
            <h2 class="fw-bold">Manage Companies</h2>
            <p class="text-secondary mb-0">
                View companies registered in the JobPortal system.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/admin-dashboard.jsp"
           class="btn btn-outline-primary">
            Back to Dashboard
        </a>
    </div>

    <div class="content-card">

        <div class="d-flex justify-content-between align-items-center mb-3">
            <h5 class="fw-bold mb-0">Registered Companies</h5>

            <span class="badge text-bg-primary">
                Total: ${companies.size()}
            </span>
        </div>

        <div class="table-responsive">
            <table class="table table-hover align-middle">

                <thead>
                <tr>
                    <th>Company ID</th>
                    <th>Company Name</th>
                    <th>Recruiter ID</th>
                    <th>Location</th>
                    <th>Website</th>
                    <th>Description</th>
                </tr>
                </thead>

                <tbody>
                <c:choose>
                    <c:when test="${empty companies}">
                        <tr>
                            <td colspan="6"
                                class="text-center py-4 text-secondary">
                                No companies found.
                            </td>
                        </tr>
                    </c:when>

                    <c:otherwise>
                        <c:forEach var="company" items="${companies}">
                            <tr>
                                <td>${company.companyId}</td>

                                <td class="company-name">
                                    <c:out value="${company.companyName}"/>
                                </td>

                                <td>${company.recruiterId}</td>

                                <td>
                                    <c:out value="${company.location}"/>
                                </td>

                                <td>
                                    <c:if test="${not empty company.website}">
                                        <c:out value="${company.website}"/>
                                    </c:if>

                                    <c:if test="${empty company.website}">
                                        <span class="text-secondary">
                                            Not provided
                                        </span>
                                    </c:if>
                                </td>

                                <td>
                                    <c:out value="${company.description}"/>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>

            </table>
        </div>

    </div>

</div>

</body>
</html>
