
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Admin Dashboard | JobPortal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"
          rel="stylesheet">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/admin-dashboard.css">
</head>

<body>

<div class="dashboard-wrapper">

    <aside class="sidebar" id="sidebar">

        <a href="${pageContext.request.contextPath}/admin/dashboard"
           class="brand">
            <span class="brand-icon">
                <i class="bi bi-briefcase-fill"></i>
            </span>
            <span>JobPortal</span>
        </a>

        <div class="sidebar-label">MAIN MENU</div>

        <nav class="sidebar-nav">
            <a class="nav-item active"
               href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-grid-1x2"></i>
                <span>Dashboard</span>
            </a>

            <a class="nav-item"
               href="${pageContext.request.contextPath}/admin/users">
                <i class="bi bi-people"></i>
                <span>Users</span>
            </a>

            <a class="nav-item"
               href="${pageContext.request.contextPath}/admin/jobs">
                <i class="bi bi-briefcase"></i>
                <span>Jobs</span>
            </a>

            <a class="nav-item"
               href="${pageContext.request.contextPath}/admin/companies">
                <i class="bi bi-buildings"></i>
                <span>Companies</span>
            </a>
        </nav>

        <div class="sidebar-bottom">
            <div class="help-card">
                <div class="help-icon">
                    <i class="bi bi-headset"></i>
                </div>
                <h6>Need assistance?</h6>
                <p>Contact support for help with your dashboard.</p>
            </div>

            <a class="nav-item logout-link"
               href="${pageContext.request.contextPath}/logout">
                <i class="bi bi-box-arrow-left"></i>
                <span>Logout</span>
            </a>
        </div>

    </aside>

    <main class="main-content">

        <header class="topbar">

            <div class="topbar-left">
                <button class="menu-toggle" id="menuToggle" type="button"
                        aria-label="Toggle navigation">
                    <i class="bi bi-list"></i>
                </button>

                <div>
                    <div class="breadcrumb-text">Pages / Dashboard</div>
                    <h4 class="page-title">Admin Dashboard</h4>
                </div>
            </div>

            <div class="topbar-right">

                <div class="search-box">
                    <i class="bi bi-search"></i>
                    <input type="text" id="dashboardSearch"
                           placeholder="Search dashboard...">
                </div>

                <button class="icon-button" type="button"
                        aria-label="Notifications">
                    <i class="bi bi-bell"></i>
                    <span class="notification-dot"></span>
                </button>

                <div class="profile">
                    <div class="profile-avatar">A</div>
                    <div class="profile-details">
                        <strong>Administrator</strong>
                        <span>System Admin</span>
                    </div>
                </div>

            </div>
        </header>

        <section class="dashboard-body">

            <c:if test="${not empty dashboardError}">
                <div class="alert alert-warning">
                    <c:out value="${dashboardError}"/>
                </div>
            </c:if>

            <div class="welcome-section">
                <div>
                    <h2>Welcome back, Admin! 👋</h2>
                    <p>Here is what's happening with your JobPortal today.</p>
                </div>

                <div class="welcome-date">
                    <i class="bi bi-calendar3"></i>
                    <span id="currentDate"></span>
                </div>
            </div>

            <div class="stats-grid">

                <div class="stat-card">
                    <div class="stat-top">
                        <span class="stat-label">Total Users</span>
                        <div class="stat-icon icon-blue">
                            <i class="bi bi-people"></i>
                        </div>
                    </div>
                    <h2><c:out value="${totalUsers != null ? totalUsers : 0}"/></h2>
                    <div class="stat-footer">
                        <span class="stat-note">Registered users</span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-top">
                        <span class="stat-label">Total Jobs</span>
                        <div class="stat-icon icon-purple">
                            <i class="bi bi-briefcase"></i>
                        </div>
                    </div>
                    <h2><c:out value="${totalJobs != null ? totalJobs : 0}"/></h2>
                    <div class="stat-footer">
                        <span class="stat-note">All posted jobs</span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-top">
                        <span class="stat-label">Companies</span>
                        <div class="stat-icon icon-orange">
                            <i class="bi bi-buildings"></i>
                        </div>
                    </div>
                    <h2><c:out value="${totalCompanies != null ? totalCompanies : 0}"/></h2>
                    <div class="stat-footer">
                        <span class="stat-note">Registered companies</span>
                    </div>
                </div>

                <div class="stat-card">
                    <div class="stat-top">
                        <span class="stat-label">Applications</span>
                        <div class="stat-icon icon-green">
                            <i class="bi bi-file-earmark-text"></i>
                        </div>
                    </div>
                    <h2><c:out value="${totalApplications != null ? totalApplications : 0}"/></h2>
                    <div class="stat-footer">
                        <span class="stat-note">Submitted applications</span>
                    </div>
                </div>

            </div>

            <div class="content-grid">

                <div class="panel chart-panel">
                    <div class="panel-header">
                        <div>
                            <h5>Applications Overview</h5>
                            <p>Application status distribution</p>
                        </div>
                        <span class="panel-badge">Overview</span>
                    </div>

                    <div class="chart-container">
                        <canvas id="applicationsChart"></canvas>
                    </div>
                </div>

                <div class="panel chart-panel">
                    <div class="panel-header">
                        <div>
                            <h5>Users by Role</h5>
                            <p>Distribution of registered users</p>
                        </div>
                    </div>

                    <div class="chart-container">
                        <canvas id="usersChart"></canvas>
                    </div>
                </div>

            </div>

            <div class="content-grid lower-grid">

                <div class="panel">
                    <div class="panel-header">
                        <div>
                            <h5>Recent Users</h5>
                            <p>Recently registered accounts</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/users"
                           class="view-all">View all <i class="bi bi-arrow-right"></i></a>
                    </div>

                    <div class="table-responsive">
                        <table class="table dashboard-table">
                            <thead>
                            <tr>
                                <th>User</th>
                                <th>Role</th>
                                <th>Registered</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="user" items="${recentUsers}">
                                <tr class="searchable-row">
                                    <td>
                                        <div class="table-user">
                                            <div class="small-avatar">
                                                <c:out value="${fn:substring(user.fullName, 0, 1)}"/>
                                            </div>
                                            <div>
                                                <strong><c:out value="${user.fullName}"/></strong>
                                                <span><c:out value="${user.email}"/></span>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="role-badge">
                                            <c:out value="${user.role}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty user.createdAt}">
                                                <c:out value="${user.createdAt}"/>
                                            </c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>

                            <c:if test="${empty recentUsers}">
                                <tr>
                                    <td colspan="3" class="empty-state">
                                        No recent users found.
                                    </td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

                <div class="panel">
                    <div class="panel-header">
                        <div>
                            <h5>Recent Jobs</h5>
                            <p>Latest job postings</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/admin/jobs"
                           class="view-all">View all <i class="bi bi-arrow-right"></i></a>
                    </div>

                    <div class="table-responsive">
                        <table class="table dashboard-table">
                            <thead>
                            <tr>
                                <th>Job Details</th>
                                <th>Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="job" items="${recentJobs}">
                                <tr class="searchable-row">
                                    <td>
                                        <div class="job-details">
                                            <strong><c:out value="${job.title}"/></strong>
                                            <span>
                                                <c:out value="${job.companyName}"/>
                                                <c:if test="${not empty job.location}">
                                                    · <c:out value="${job.location}"/>
                                                </c:if>
                                            </span>
                                        </div>
                                    </td>
                                    <td>
                                        <span class="status-badge
                                            ${fn:toLowerCase(job.status) eq 'open' ? 'status-open' : 'status-closed'}">
                                            <c:out value="${job.status}"/>
                                        </span>
                                    </td>
                                </tr>
                            </c:forEach>

                            <c:if test="${empty recentJobs}">
                                <tr>
                                    <td colspan="2" class="empty-state">
                                        No recent jobs found.
                                    </td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

            </div>

            <div class="panel applications-panel">
                <div class="panel-header">
                    <div>
                        <h5>Recent Applications</h5>
                        <p>Latest applications submitted by job seekers</p>
                    </div>
                </div>

                <div class="table-responsive">
                    <table class="table dashboard-table">
                        <thead>
                        <tr>
                            <th>Applicant</th>
                            <th>Job Title</th>
                            <th>Status</th>
                            <th>Applied At</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="application" items="${recentApplications}">
                            <tr class="searchable-row">
                                <td>
                                    <strong><c:out value="${application.applicantName}"/></strong>
                                </td>
                                <td><c:out value="${application.jobTitle}"/></td>
                                <td>
                                    <span class="status-badge
                                        ${fn:toLowerCase(application.status) eq 'accepted' ? 'status-open' :
                                          fn:toLowerCase(application.status) eq 'rejected' ? 'status-rejected' : 'status-pending'}">
                                        <c:out value="${application.status}"/>
                                    </span>
                                </td>
                                <td><c:out value="${application.appliedAt}"/></td>
                            </tr>
                        </c:forEach>

                        <c:if test="${empty recentApplications}">
                            <tr>
                                <td colspan="4" class="empty-state">
                                    No recent applications found.
                                </td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>

            <footer class="dashboard-footer">
                <span>© 2026 JobPortal Admin Dashboard</span>
                <span>Built for better hiring management</span>
            </footer>

        </section>

    </main>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

<script>
    window.jobPortalDashboard = {
        applicationLabels: [
            <c:forEach var="entry" items="${applicationsByStatus}" varStatus="loop">
                "${fn:escapeXml(entry.key)}"<c:if test="${!loop.last}">,</c:if>
            </c:forEach>
        ],
        applicationValues: [
            <c:forEach var="entry" items="${applicationsByStatus}" varStatus="loop">
                ${entry.value}<c:if test="${!loop.last}">,</c:if>
            </c:forEach>
        ],
        userLabels: [
            <c:forEach var="entry" items="${usersByRole}" varStatus="loop">
                "${fn:escapeXml(entry.key)}"<c:if test="${!loop.last}">,</c:if>
            </c:forEach>
        ],
        userValues: [
            <c:forEach var="entry" items="${usersByRole}" varStatus="loop">
                ${entry.value}<c:if test="${!loop.last}">,</c:if>
            </c:forEach>
        ]
    };
</script>

<script src="${pageContext.request.contextPath}/assets/js/admin-dashboard.js"></script>

</body>
</html>
