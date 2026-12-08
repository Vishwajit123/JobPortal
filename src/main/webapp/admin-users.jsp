
<%@ page isELIgnored="false" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Users | JobPortal Admin</title>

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
            max-width: 1300px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .content-card {
            background: white;
            border-radius: 14px;
            padding: 25px;
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.06);
        }

        .filter-card {
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            padding: 20px;
            margin-bottom: 24px;
        }

        .table th {
            background: #eef2ff;
            white-space: nowrap;
        }

        .role-badge, .status-badge {
            display: inline-block;
            padding: 6px 10px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
        }

        .ADMIN {
            background: #fee2e2;
            color: #991b1b;
        }

        .RECRUITER {
            background: #dbeafe;
            color: #1e40af;
        }

        .JOB_SEEKER {
            background: #dcfce7;
            color: #166534;
        }

        .status-active {
            background: #dcfce7;
            color: #166534;
        }

        .status-inactive {
            background: #fee2e2;
            color: #991b1b;
        }

        .action-form {
            display: inline;
        }

        .pagination .page-link {
            color: #172554;
        }

        .pagination .active .page-link {
            background: #172554;
            border-color: #172554;
            color: white;
        }
    </style>
</head>

<body>

<nav class="navbar navbar-expand-lg px-4 py-3">
    <a class="navbar-brand"
       href="${pageContext.request.contextPath}/admin-dashboard.jsp">
        JobPortal Admin
    </a>
</nav>

<div class="page-container">

    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
            <h2 class="fw-bold">Manage Users</h2>
            <p class="text-secondary mb-0">
                Search, filter, and manage registered JobPortal accounts.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/admin-dashboard.jsp"
           class="btn btn-outline-primary">
            Back to Dashboard
        </a>
    </div>

    <!-- Success and error messages -->
    <c:if test="${param.success == 'statusupdated'}">
        <div class="alert alert-success alert-dismissible fade show">
            Account status updated successfully.
            <button type="button" class="btn-close"
                    data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <c:if test="${param.error == 'updatefailed'}">
        <div class="alert alert-danger">
            Unable to update the account. The user may not exist,
            or the account may not be eligible for this action.
        </div>
    </c:if>

    <div class="content-card">

        <!-- Search and filter form -->
        <div class="filter-card">
            <h5 class="fw-bold mb-3">Search and Filter Users</h5>

            <form action="${pageContext.request.contextPath}/admin/users"
                  method="get">

                <div class="row g-3 align-items-end">

                    <div class="col-md-6 col-lg-4">
                        <label for="search" class="form-label">
                            Search Name or Email
                        </label>
                        <input type="text"
                               id="search"
                               name="search"
                               class="form-control"
                               placeholder="Enter name or email"
                               value="<c:out value='${searchValue}'/>">
                    </div>

                    <div class="col-md-6 col-lg-3">
                        <label for="role" class="form-label">
                            Filter by Role
                        </label>
                        <select id="role" name="role" class="form-select">
                            <option value=""
                                ${empty selectedRole ? 'selected' : ''}>
                                All Roles
                            </option>
                            <option value="ADMIN"
                                ${selectedRole == 'ADMIN' ? 'selected' : ''}>
                                Admin
                            </option>
                            <option value="RECRUITER"
                                ${selectedRole == 'RECRUITER' ? 'selected' : ''}>
                                Recruiter
                            </option>
                            <option value="JOB_SEEKER"
                                ${selectedRole == 'JOB_SEEKER' ? 'selected' : ''}>
                                Job Seeker
                            </option>
                        </select>
                    </div>

                    <div class="col-md-6 col-lg-3">
                        <label for="status" class="form-label">
                            Account Status
                        </label>
                        <select id="status" name="status" class="form-select">
                            <option value=""
                                ${empty selectedStatus ? 'selected' : ''}>
                                All Statuses
                            </option>
                            <option value="ACTIVE"
                                ${selectedStatus == 'ACTIVE' ? 'selected' : ''}>
                                Active
                            </option>
                            <option value="INACTIVE"
                                ${selectedStatus == 'INACTIVE' ? 'selected' : ''}>
                                Inactive
                            </option>
                        </select>
                    </div>

                    <div class="col-md-6 col-lg-2 d-flex gap-2">
                        <button type="submit" class="btn btn-primary">
                            Search
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/users"
                           class="btn btn-outline-secondary">
                            Reset
                        </a>
                    </div>

                </div>
            </form>
        </div>

        <!-- Matching count -->
        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
            <h5 class="fw-bold mb-0">Registered Users</h5>
            <span class="badge text-bg-primary">
                Matching Users: ${totalMatchingUsers}
            </span>
        </div>

        <!-- Users table -->
        <div class="table-responsive">
            <table class="table table-hover align-middle">

                <thead>
                <tr>
                    <th>User ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Phone</th>
                    <th>Account Status</th>
                    <th>Actions</th>
                </tr>
                </thead>

                <tbody>
                <c:choose>
                    <c:when test="${empty users}">
                        <tr>
                            <td colspan="7"
                                class="text-center py-4 text-secondary">
                                No users found matching your search or filters.
                            </td>
                        </tr>
                    </c:when>

                    <c:otherwise>
                        <c:forEach var="user" items="${users}">
                            <tr>
                                <td>${user.userId}</td>

                                <td><c:out value="${user.fullName}"/></td>

                                <td><c:out value="${user.email}"/></td>

                                <td>
                                    <span class="role-badge ${user.role}">
                                        <c:out value="${user.role}"/>
                                    </span>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${not empty user.phone}">
                                            <c:out value="${user.phone}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-secondary">
                                                Not provided
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${user.accountStatus == 'ACTIVE'}">
                                            <span class="status-badge status-active">
                                                ACTIVE
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="status-badge status-inactive">
                                                <c:out value="${user.accountStatus}"/>
                                            </span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:if test="${user.role != 'ADMIN'}">
                                        <form class="action-form"
                                              action="${pageContext.request.contextPath}/admin/update-user-status"
                                              method="post">

                                            <input type="hidden"
                                                   name="userId"
                                                   value="${user.userId}">

                                            <c:choose>
                                                <c:when test="${user.accountStatus == 'ACTIVE'}">
                                                    <input type="hidden"
                                                           name="status"
                                                           value="INACTIVE">
                                                    <button type="submit"
                                                            class="btn btn-sm btn-danger"
                                                            onclick="return confirm('Are you sure you want to deactivate this account?')">
                                                        Deactivate
                                                    </button>
                                                </c:when>

                                                <c:otherwise>
                                                    <input type="hidden"
                                                           name="status"
                                                           value="ACTIVE">
                                                    <button type="submit"
                                                            class="btn btn-sm btn-success">
                                                        Activate
                                                    </button>
                                                </c:otherwise>
                                            </c:choose>
                                        </form>
                                    </c:if>

                                    <c:if test="${user.role == 'ADMIN'}">
                                        <span class="text-secondary small">
                                            Protected
                                        </span>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
                </tbody>

            </table>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <nav aria-label="User pagination" class="mt-4">
                <ul class="pagination justify-content-center flex-wrap">

                    <!-- Previous -->
                    <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                        <c:choose>
                            <c:when test="${currentPage > 1}">
                                <c:url var="previousUrl" value="/admin/users">
                                    <c:param name="page" value="${currentPage - 1}"/>
                                    <c:param name="search" value="${searchValue}"/>
                                    <c:param name="role" value="${selectedRole}"/>
                                    <c:param name="status" value="${selectedStatus}"/>
                                </c:url>
                              <a class="page-link" href="${previousUrl}">
                                  Previous
                              </a>
                            </c:when>
                            <c:otherwise>
                                <span class="page-link">Previous</span>
                            </c:otherwise>
                        </c:choose>
                    </li>

                    <!-- Page numbers -->
                    <c:forEach var="p" begin="1" end="${totalPages}">
                        <li class="page-item ${p == currentPage ? 'active' : ''}">
                            <c:url var="pageUrl" value="/admin/users">
                                <c:param name="page" value="${p}"/>
                                <c:param name="search" value="${searchValue}"/>
                                <c:param name="role" value="${selectedRole}"/>
                                <c:param name="status" value="${selectedStatus}"/>
                            </c:url>

                         <a class="page-link" href="${pageUrl}">
                             ${p}
                         </a>
                        </li>
                    </c:forEach>

                    <!-- Next -->
                    <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                        <c:choose>
                            <c:when test="${currentPage < totalPages}">
                                <c:url var="nextUrl" value="/admin/users">
                                    <c:param name="page" value="${currentPage + 1}"/>
                                    <c:param name="search" value="${searchValue}"/>
                                    <c:param name="role" value="${selectedRole}"/>
                                    <c:param name="status" value="${selectedStatus}"/>
                                </c:url>
                              <a class="page-link" href="${nextUrl}">
                                  Next
                              </a>
                            </c:when>
                            <c:otherwise>
                                <span class="page-link">Next</span>
                            </c:otherwise>
                        </c:choose>
                    </li>

                </ul>
            </nav>
        </c:if>

        <div class="text-center text-secondary small mt-2">
            Page ${currentPage} of ${totalPages}
            &middot; ${totalMatchingUsers} matching users
            &middot; 10 users per page
        </div>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
