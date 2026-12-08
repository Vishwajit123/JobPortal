
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<%
    if (session.getAttribute("userId") == null
            || !"JOB_SEEKER".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Job Seeker Dashboard - Job Portal</title>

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

        .notification-badge {
            font-size: 12px;
            vertical-align: middle;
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
                        Job Seeker Workspace
                    </p>
                </div>
            </div>

            <span class="badge text-bg-primary px-3 py-2">
                JOB SEEKER
            </span>

        </div>

        <hr class="mb-4">

        <!-- Welcome -->
        <div class="mb-4">
            <h2 class="welcome-title">
                Welcome,
                <%= session.getAttribute("userName") != null
                    ? session.getAttribute("userName")
                    : "Job Seeker" %>!
            </h2>

            <p class="text-secondary">
                Manage your job search and applications from one place.
            </p>
        </div>

        <!-- Dashboard Cards -->
        <div class="row g-4">

            <!-- Browse Jobs -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/jobs"
                   class="feature-card">

                    <div class="feature-icon text-primary">
                        &#128269;
                    </div>

                    <h5 class="feature-title">Browse Jobs</h5>

                    <p class="feature-description">
                        Discover job opportunities and find a role
                        that matches your skills.
                    </p>
                </a>
            </div>

            <!-- My Applications -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/my-applications"
                   class="feature-card">

                    <div class="feature-icon text-success">
                        &#128196;
                    </div>

                    <h5 class="feature-title">My Applications</h5>

                    <p class="feature-description">
                        View your submitted applications and check
                        their current status.
                    </p>
                </a>
            </div>

            <!-- Notifications -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/notifications"
                   class="feature-card">

                    <div class="feature-icon text-warning">
                        &#128276;
                    </div>

                    <h5 class="feature-title">
                        Notifications

                        <%
                            Object countObject = request.getAttribute("unreadCount");
                            int unreadCount = countObject instanceof Number
                                    ? ((Number) countObject).intValue()
                                    : 0;

                            if (unreadCount > 0) {
                        %>
                            <span class="badge rounded-pill bg-danger notification-badge">
                                <%= unreadCount %> unread
                            </span>
                        <%
                            }
                        %>
                    </h5>

                    <p class="feature-description">
                        Get updates when recruiters shortlist, reject,
                        or hire you.
                    </p>
                </a>
            </div>

            <!-- My Profile -->
            <div class="col-12 col-md-6">
                <a href="<%= request.getContextPath() %>/my-profile"
                   class="feature-card">

                    <div class="feature-icon" style="color: #7c3aed;">
                        &#128100;
                    </div>

                    <h5 class="feature-title">My Profile</h5>

                    <p class="feature-description">
                        View and update your name, email address,
                        and phone number.
                    </p>
                </a>
            </div>

            <!-- Logout -->
            <div class="col-12 col-md-6">
                <form action="<%= request.getContextPath() %>/logout"
                      method="post"
                      class="h-100">

                    <button type="submit"
                            class="feature-card text-start w-100 h-100">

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

        <div class="dashboard-footer text-center">
            Job Portal &copy; 2026 | Your next opportunity starts here.
        </div>

    </div>

</div>

</body>
</html>