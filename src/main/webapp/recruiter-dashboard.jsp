
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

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

    <title>Recruiter Dashboard - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background-color: #f3f6fb;
            font-family: Arial, sans-serif;
            color: #1e293b;
        }

        .dashboard-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 14px;
            padding: 28px;
            box-shadow: 0 4px 15px rgba(15, 23, 42, 0.05);
        }

        .brand-icon {
            width: 50px;
            height: 50px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 12px;
            background: #dbeafe;
            color: #1d4ed8;
            font-size: 25px;
        }

        .welcome-title {
            font-weight: 700;
            color: #172554;
        }

        .feature-card {
            display: block;
            width: 100%;
            height: 100%;
            padding: 24px;
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            text-decoration: none;
            color: #1e293b;
            transition: transform 0.2s, box-shadow 0.2s;
        }

        .feature-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 22px rgba(15, 23, 42, 0.09);
            color: #1d4ed8;
        }

        button.feature-card {
            font-family: inherit;
            cursor: pointer;
            text-align: left;
        }

        .feature-icon {
            font-size: 30px;
            margin-bottom: 14px;
        }

        .feature-title {
            font-size: 18px;
            font-weight: 700;
            margin-bottom: 8px;
        }

        .feature-description {
            color: #64748b;
            font-size: 14px;
            margin-bottom: 0;
        }

        .dashboard-footer {
            color: #64748b;
            font-size: 13px;
        }
    </style>
</head>

<body>

<div class="container py-5">
    <div class="dashboard-card">

        <!-- Header -->
        <div class="d-flex flex-wrap justify-content-between
                    align-items-center gap-3 mb-4">

            <div class="d-flex align-items-center gap-3">
                <div class="brand-icon">&#128188;</div>

                <div>
                    <h3 class="mb-1 fw-bold">Job Portal</h3>
                    <p class="text-secondary mb-0">
                        Recruiter Workspace
                    </p>
                </div>
            </div>

            <span class="badge text-bg-primary px-3 py-2">
                RECRUITER
            </span>
        </div>

        <hr class="mb-4">

        <!-- Welcome Section -->
        <div class="mb-4">
            <h2 class="welcome-title">
                Welcome,
                <%= session.getAttribute("userName") != null
                    ? session.getAttribute("userName")
                    : "Recruiter" %>!
            </h2>

            <p class="text-secondary">
                Manage your job postings, company details, and candidate
                applications from one place.
            </p>
        </div>

        <!-- Dashboard Features -->
        <div class="row g-4">

            <!-- Post a Job -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/post-job.jsp"
                   class="feature-card">

                    <div class="feature-icon text-primary">
                        &#10133;
                    </div>

                    <h5 class="feature-title">Post a Job</h5>

                    <p class="feature-description">
                        Create a new job posting and find suitable candidates
                        for your company.
                    </p>
                </a>
            </div>

            <!-- Manage My Jobs -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/my-jobs"
                   class="feature-card">

                    <div class="feature-icon text-success">
                        &#128203;
                    </div>

                    <h5 class="feature-title">Manage My Jobs</h5>

                    <p class="feature-description">
                        View your job postings and close or reopen
                        positions when needed.
                    </p>
                </a>
            </div>

            <!-- View Applicants - Updated Link -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/recruiter/applicants"
                   class="feature-card">

                    <div class="feature-icon" style="color: #7c3aed;">
                        &#128101;
                    </div>

                    <h5 class="feature-title">View Applicants</h5>

                    <p class="feature-description">
                        Review candidate details, view cover letters,
                        and shortlist or reject applicants.
                    </p>
                </a>
            </div>

            <!-- Register Company -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/company/register"
                   class="feature-card">

                    <div class="feature-icon text-primary">
                        &#127970;
                    </div>

                    <h5 class="feature-title">Register Company</h5>

                    <p class="feature-description">
                        Register your company name, website, location,
                        and description to manage your company's job postings.
                    </p>
                </a>
            </div>

            <!-- Logout -->
            <div class="col-12 col-md-6">
                <form action="<%= request.getContextPath() %>/logout"
                      method="post"
                      class="h-100">

                    <button type="submit" class="feature-card h-100">

                        <div class="feature-icon text-danger">
                            &#128682;
                        </div>

                        <h5 class="feature-title">Logout</h5>

                        <p class="feature-description">
                            Securely log out of your Job Portal account.
                        </p>
                    </button>
                </form>
            </div>

        </div>

        <hr class="mt-5">

        <!-- Footer -->
        <div class="dashboard-footer text-center">
            Job Portal &copy; 2026 | Connecting talent with opportunity.
        </div>

    </div>
</div>

</body>
</html>
