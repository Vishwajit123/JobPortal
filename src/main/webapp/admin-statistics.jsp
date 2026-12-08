
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Admin Statistics | JobPortal</title>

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
            text-decoration: none;
        }

        .page-container {
            max-width: 1200px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .stat-card {
            background: white;
            border-radius: 16px;
            padding: 28px;
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.06);
            height: 100%;
            border-left: 5px solid #2563eb;
            transition: transform 0.2s ease, box-shadow 0.2s ease;
        }

        .stat-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.10);
        }

        .stat-label {
            color: #64748b;
            font-size: 15px;
            margin-bottom: 12px;
        }

        .stat-number {
            color: #172554;
            font-size: 36px;
            font-weight: bold;
        }

        .stat-icon {
            font-size: 28px;
            margin-bottom: 12px;
        }

        .open-jobs {
            border-left-color: #16a34a;
        }

        .closed-jobs {
            border-left-color: #dc2626;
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
            <h2 class="fw-bold">Admin Statistics</h2>
            <p class="text-secondary mb-0">
                Overview of your JobPortal platform.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/admin-dashboard.jsp"
           class="btn btn-outline-primary">
            Back to Dashboard
        </a>
    </div>

    <div class="row g-4">

        <!-- Total Users -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card">
                <div class="stat-icon">👥</div>
                <div class="stat-label">Total Users</div>
                <div class="stat-number">
                    <c:out value="${totalUsers}"/>
                </div>
            </div>
        </div>

        <!-- Total Jobs -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card">
                <div class="stat-icon">💼</div>
                <div class="stat-label">Total Jobs</div>
                <div class="stat-number">
                    <c:out value="${totalJobs}"/>
                </div>
            </div>
        </div>

        <!-- Total Companies -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card">
                <div class="stat-icon">🏢</div>
                <div class="stat-label">Total Companies</div>
                <div class="stat-number">
                    <c:out value="${totalCompanies}"/>
                </div>
            </div>
        </div>

        <!-- Total Applications -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card">
                <div class="stat-icon">📄</div>
                <div class="stat-label">Total Applications</div>
                <div class="stat-number">
                    <c:out value="${totalApplications}"/>
                </div>
            </div>
        </div>

        <!-- Open Jobs -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card open-jobs">
                <div class="stat-icon">🟢</div>
                <div class="stat-label">Open Jobs</div>
                <div class="stat-number">
                    <c:out value="${openJobs}"/>
                </div>
            </div>
        </div>

        <!-- Closed Jobs -->
        <div class="col-md-6 col-lg-4">
            <div class="stat-card closed-jobs">
                <div class="stat-icon">🔒</div>
                <div class="stat-label">Closed Jobs</div>
                <div class="stat-number">
                    <c:out value="${closedJobs}"/>
                </div>
            </div>
        </div>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
