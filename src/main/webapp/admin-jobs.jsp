
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage Jobs | JobPortal Admin</title>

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

        .status-badge {
            display: inline-block;
            padding: 6px 10px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: bold;
        }

        .status-open {
            background: #dcfce7;
            color: #166534;
        }

        .status-closed {
            background: #fee2e2;
            color: #991b1b;
        }
    </style>
</head>

<body>

<!-- Navigation -->
<nav class="navbar px-4 py-3">
    <a class="navbar-brand"
       href="${pageContext.request.contextPath}/admin-dashboard.jsp">
        JobPortal Admin
    </a>
</nav>

<div class="page-container">

    <!-- Page heading -->
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
        <div>
            <h2 class="fw-bold">Manage Jobs</h2>
            <p class="text-secondary mb-0">
                Search, filter, review, and manage job listings.
            </p>
        </div>

        <a href="${pageContext.request.contextPath}/admin-dashboard.jsp"
           class="btn btn-outline-primary">
            Back to Dashboard
        </a>
    </div>

    <!-- Success message -->
    <c:if test="${param.success == 'statusupdated'}">
        <div class="alert alert-success alert-dismissible fade show">
            Job status updated successfully.

            <button type="button"
                    class="btn-close"
                    data-bs-dismiss="alert"
                    aria-label="Close">
            </button>
        </div>
    </c:if>

    <!-- Error message -->
    <c:if test="${param.error == 'updatefailed'}">
        <div class="alert alert-danger">
            Unable to update job status. Check that the job exists.
        </div>
    </c:if>

    <div class="content-card">

        <!-- Search and filter form -->
        <div class="filter-card">

            <h5 class="fw-bold mb-3">
                Search and Filter Jobs
            </h5>

            <form action="${pageContext.request.contextPath}/admin/jobs"
                  method="get">

                <div class="row g-3 align-items-end">

                    <!-- Search field -->
                    <div class="col-md-7 col-lg-7">

                        <label for="search" class="form-label">
                            Search Job Title, Company, or Location
                        </label>

                        <input type="text"
                               id="search"
                               name="search"
                               class="form-control"
                               placeholder="e.g. Java Developer, Pune, Tech Solutions"
                               value="<c:out value='${searchValue}'/>">

                    </div>

                    <!-- Status filter -->
                    <div class="col-md-5 col-lg-3">

                        <label for="status" class="form-label">
                            Filter by Status
                        </label>

                        <select id="status"
                                name="status"
                                class="form-select">

                            <option value=""
                                ${empty selectedStatus ? 'selected' : ''}>
                                All Statuses
                            </option>

                            <option value="OPEN"
                                ${selectedStatus == 'OPEN' ? 'selected' : ''}>
                                Open
                            </option>

                            <option value="CLOSED"
                                ${selectedStatus == 'CLOSED' ? 'selected' : ''}>
                                Closed
                            </option>

                        </select>

                    </div>

                    <!-- Search and reset buttons -->
                    <div class="col-md-12 col-lg-2 d-flex gap-2">

                        <button type="submit" class="btn btn-primary">
                            Search
                        </button>

                        <a href="${pageContext.request.contextPath}/admin/jobs"
                           class="btn btn-outline-secondary">
                            Reset
                        </a>

                    </div>

                </div>
            </form>

        </div>

        <!-- Table heading and total matching count -->
        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">

            <h5 class="fw-bold mb-0">
                Job Listings
            </h5>

            <span class="badge text-bg-primary">
                Matching Jobs:
                <c:out value="${totalMatchingJobs}"/>
            </span>

        </div>

        <!-- Jobs table -->
        <div class="table-responsive">

            <table class="table table-hover align-middle">

                <thead>
                <tr>
                    <th>Job ID</th>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Location</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
                </thead>

                <tbody>

                <c:choose>


                    <c:when test="${empty jobs}">

                        <tr>
                            <td colspan="6"
                                class="text-center py-4 text-secondary">

                                No jobs found matching your search or filters.

                            </td>
                        </tr>

                    </c:when>


                    <c:otherwise>

                        <c:forEach var="job" items="${jobs}">

                            <tr>

                                <td>
                                    <c:out value="${job.jobId}"/>
                                </td>

                                <td>
                                    <c:out value="${job.title}"/>
                                </td>

                                <td>
                                    <c:out value="${job.companyName}"/>
                                </td>

                                <td>
                                    <c:out value="${job.location}"/>
                                </td>

                                <!-- Job status -->
                                <td>

                                    <c:choose>

                                        <c:when test="${job.status == 'OPEN'}">

                                            <span class="status-badge status-open">
                                                OPEN
                                            </span>

                                        </c:when>

                                        <c:otherwise>

                                            <span class="status-badge status-closed">
                                                <c:out value="${job.status}"/>
                                            </span>

                                        </c:otherwise>

                                    </c:choose>

                                </td>

                                <!-- Close and reopen actions -->
                                <td>

                                    <form action="${pageContext.request.contextPath}/admin/update-job-status"
                                          method="post">

                                        <input type="hidden"
                                               name="jobId"
                                               value="${job.jobId}">

                                        <c:choose>


                                            <c:when test="${job.status == 'OPEN'}">

                                                <input type="hidden"
                                                       name="status"
                                                       value="CLOSED">

                                                <button type="submit"
                                                        class="btn btn-sm btn-danger"
                                                        onclick="return confirm('Are you sure you want to close this job?')">

                                                    Close Job

                                                </button>

                                            </c:when>


                                            <c:otherwise>

                                                <input type="hidden"
                                                       name="status"
                                                       value="OPEN">

                                                <button type="submit"
                                                        class="btn btn-sm btn-success"
                                                        onclick="return confirm('Reopen this job listing?')">

                                                    Reopen Job

                                                </button>

                                            </c:otherwise>

                                        </c:choose>

                                    </form>

                                </td>

                            </tr>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

                </tbody>

            </table>

        </div>

        <!-- Pagination controls -->
        <c:if test="${totalPages > 1}">

            <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mt-4">

                <!-- Current page information -->
                <div class="text-secondary">

                    Page <c:out value="${currentPage}"/> of
                    <c:out value="${totalPages}"/>

                </div>

                <nav aria-label="Job listing pagination">

                    <ul class="pagination mb-0">

                        <!-- Previous button -->
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">

                            <c:choose>

                                <c:when test="${currentPage > 1}">

                                    <c:url var="previousPageUrl" value="/admin/jobs">

                                        <c:param name="search" value="${searchValue}"/>
                                        <c:param name="status" value="${selectedStatus}"/>
                                        <c:param name="page" value="${currentPage - 1}"/>

                                    </c:url>

                                    <a class="page-link"
                                       href="${previousPageUrl}">
                                        Previous
                                    </a>

                                </c:when>

                                <c:otherwise>

                                    <span class="page-link">
                                        Previous
                                    </span>

                                </c:otherwise>

                            </c:choose>

                        </li>

                        <!-- Page number links -->
                        <c:forEach var="pageNumber"
                                   begin="1"
                                   end="${totalPages}">

                            <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">

                                <c:url var="numberPageUrl" value="/admin/jobs">

                                    <c:param name="search" value="${searchValue}"/>
                                    <c:param name="status" value="${selectedStatus}"/>
                                    <c:param name="page" value="${pageNumber}"/>

                                </c:url>

                                <a class="page-link"
                                   href="${numberPageUrl}"
                                   <c:if test="${pageNumber == currentPage}">
                                       aria-current="page"
                                   </c:if>>

                                    <c:out value="${pageNumber}"/>

                                </a>

                            </li>

                        </c:forEach>

                        <!-- Next button -->
                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">

                            <c:choose>

                                <c:when test="${currentPage < totalPages}">

                                    <c:url var="nextPageUrl" value="/admin/jobs">

                                        <c:param name="search" value="${searchValue}"/>
                                        <c:param name="status" value="${selectedStatus}"/>
                                        <c:param name="page" value="${currentPage + 1}"/>

                                    </c:url>

                                    <a class="page-link"
                                       href="${nextPageUrl}">
                                        Next
                                    </a>

                                </c:when>

                                <c:otherwise>

                                    <span class="page-link">
                                        Next
                                    </span>

                                </c:otherwise>

                            </c:choose>

                        </li>

                    </ul>

                </nav>

            </div>

        </c:if>

        <!-- No matching jobs -->
        <c:if test="${totalMatchingJobs == 0}">

            <p class="text-secondary small mt-3 mb-0">
                No matching jobs are available to display.
            </p>

        </c:if>

    </div>

</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

</body>
</html>
