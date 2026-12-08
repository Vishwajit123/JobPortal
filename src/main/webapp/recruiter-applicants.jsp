
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<%
    if (session.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    if (!"RECRUITER".equals(session.getAttribute("role"))) {
        response.sendError(
            jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN,
            "This page is available only to recruiters."
        );
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Manage Applicants - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: #f3f6fb;
            font-family: Arial, sans-serif;
            color: #1e293b;
        }

        .page-card {
            background: #fff;
            border: 1px solid #e2e8f0;
            border-radius: 14px;
            padding: 28px;
            box-shadow: 0 4px 15px rgba(15, 23, 42, 0.05);
        }

        .applicant-card {
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            padding: 22px;
            background: #fff;
        }

        .applicant-name {
            font-size: 18px;
            font-weight: 700;
        }

        .muted {
            color: #64748b;
        }

        .cover-letter {
            background: #f8fafc;
            border-radius: 8px;
            padding: 12px;
            white-space: pre-wrap;
            overflow-wrap: anywhere;
        }

        .status {
            display: inline-block;
            padding: 6px 10px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 700;
        }

        .status-applied {
            background: #dbeafe;
            color: #1d4ed8;
        }

        .status-shortlisted {
            background: #dcfce7;
            color: #166534;
        }

        .status-rejected {
            background: #fee2e2;
            color: #991b1b;
        }

        .status-hired {
            background: #ede9fe;
            color: #5b21b6;
        }
    </style>
</head>

<body>

<div class="container py-5">
    <div class="page-card">

        <!-- Header -->
        <div class="d-flex flex-wrap justify-content-between
                    align-items-center gap-3 mb-4">

            <div>
                <h2 class="fw-bold mb-2">Manage Applicants</h2>

                <p class="muted mb-0">
                    Review applications received for your company's jobs.
                </p>
            </div>

            <a href="${pageContext.request.contextPath}/recruiter-dashboard.jsp"
               class="btn btn-outline-primary">
                Back to Dashboard
            </a>
        </div>

        <hr>

        <!-- Success Message -->
        <c:if test="${param.success == 'updated'}">
            <div class="alert alert-success">
                Application status updated successfully.
            </div>
        </c:if>

        <!-- Error Message -->
        <c:if test="${param.error == 'update'}">
            <div class="alert alert-danger">
                Unable to update the application status.
                Please check the application and try again.
            </div>
        </c:if>

        <!-- Empty State -->
        <c:if test="${empty applicants}">
            <div class="text-center py-5">
                <div style="font-size: 48px;">&#128101;</div>

                <h4 class="mt-3">No Applicants Yet</h4>

                <p class="muted">
                    Applicants will appear here when candidates apply
                    for jobs posted by your company.
                </p>

                <a href="${pageContext.request.contextPath}/my-jobs"
                   class="btn btn-primary mt-2">
                    View My Jobs
                </a>
            </div>
        </c:if>

        <!-- Applicant List -->
        <c:if test="${not empty applicants}">

            <p class="muted mb-4">
                Total applications:
                <strong><c:out value="${fn:length(applicants)}"/></strong>
            </p>

            <div class="row g-4">

                <c:forEach var="applicant" items="${applicants}">

                    <div class="col-12">
                        <div class="applicant-card">

                            <!-- Applicant Information -->
                            <div class="d-flex flex-wrap
                                        justify-content-between
                                        align-items-start gap-3">

                                <div>
                                    <div class="applicant-name">
                                        <c:out value="${applicant.applicantName}"/>
                                    </div>

                                    <div class="muted mt-1">
                                        <c:out value="${applicant.email}"/>
                                    </div>

                                    <div class="mt-3">
                                        <strong>Applied for:</strong>
                                        <c:out value="${applicant.jobTitle}"/>
                                    </div>

                                    <div class="muted mt-1">
                                        Application ID:
                                        <c:out value="${applicant.applicationId}"/>
                                        |
                                        Job ID:
                                        <c:out value="${applicant.jobId}"/>
                                    </div>

                                    <div class="muted mt-1">
                                        Applied on:
                                        <c:out value="${applicant.appliedAt}"/>
                                    </div>
                                </div>

                                <!-- Application Status -->
                                <div>
                                    <c:choose>

                                        <c:when test="${applicant.status == 'SHORTLISTED'}">
                                            <span class="status status-shortlisted">
                                                SHORTLISTED
                                            </span>
                                        </c:when>

                                        <c:when test="${applicant.status == 'REJECTED'}">
                                            <span class="status status-rejected">
                                                REJECTED
                                            </span>
                                        </c:when>

                                        <c:when test="${applicant.status == 'HIRED'}">
                                            <span class="status status-hired">
                                                HIRED
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="status status-applied">
                                                <c:out value="${applicant.status}"/>
                                            </span>
                                        </c:otherwise>

                                    </c:choose>
                                </div>

                            </div>

                            <!-- Cover Letter -->
                            <div class="mt-4">
                                <h6 class="fw-bold">Cover Letter</h6>

                                <div class="cover-letter">
                                    <c:choose>
                                        <c:when test="${not empty applicant.coverLetter}">
                                            <c:out value="${applicant.coverLetter}"/>
                                        </c:when>

                                        <c:otherwise>
                                            No cover letter provided.
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <!-- Application Status Actions -->
                            <div class="d-flex flex-wrap gap-2 mt-4">

                                <c:if test="${applicant.status != 'REJECTED'
                                               and applicant.status != 'HIRED'}">

                                    <!-- Shortlist -->
                                    <form action="${pageContext.request.contextPath}/update-application-status"
                                          method="post">

                                        <input type="hidden"
                                               name="applicationId"
                                               value="${applicant.applicationId}">

                                        <input type="hidden"
                                               name="status"
                                               value="SHORTLISTED">

                                        <button type="submit"
                                                class="btn btn-success btn-sm">
                                            Shortlist
                                        </button>
                                    </form>

                                    <!-- Reject -->
                                    <form action="${pageContext.request.contextPath}/update-application-status"
                                          method="post">

                                        <input type="hidden"
                                               name="applicationId"
                                               value="${applicant.applicationId}">

                                        <input type="hidden"
                                               name="status"
                                               value="REJECTED">

                                        <button type="submit"
                                                class="btn btn-danger btn-sm">
                                            Reject
                                        </button>
                                    </form>

                                    <!-- Mark as Hired -->
                                    <form action="${pageContext.request.contextPath}/update-application-status"
                                          method="post">

                                        <input type="hidden"
                                               name="applicationId"
                                               value="${applicant.applicationId}">

                                        <input type="hidden"
                                               name="status"
                                               value="HIRED">

                                        <button type="submit"
                                                class="btn btn-primary btn-sm">
                                            Mark as Hired
                                        </button>
                                    </form>

                                </c:if>

                                <c:if test="${applicant.status == 'REJECTED'
                                               or applicant.status == 'HIRED'}">
                                    <span class="text-secondary small align-self-center">
                                        No further status actions available.
                                    </span>
                                </c:if>

                            </div>



<!-- Applicant Resume -->
<div class="mt-4">
    <c:choose>
        <c:when test="${applicant.resumeAvailable}">
            <a href="${pageContext.request.contextPath}/download-resume?applicantId=${applicant.applicantId}"
               class="btn btn-outline-primary btn-sm">
                Download Resume (PDF)
            </a>
        </c:when>

        <c:otherwise>
            <span class="badge text-bg-secondary">
                Resume Not Uploaded
            </span>
        </c:otherwise>
    </c:choose>
</div>



                        </div>
                    </div>

                </c:forEach>

            </div>
        </c:if>

    </div>
</div>

</body>
</html>
