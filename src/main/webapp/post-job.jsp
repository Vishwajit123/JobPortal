
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>

<!DOCTYPE html>
<html>
<head>
    <title>Post a Job - JobPortal</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>
<body class="bg-light">

<div class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 750px;">
        <div class="card-body p-4">

            <h2 class="mb-4">Post a New Job</h2>

           <form action="<%= request.getContextPath() %>/post-job"
                 method="post">

                <div class="mb-3">
                    <label class="form-label" for="title">Job Title</label>
                    <input type="text" id="title" name="title"
                           class="form-control" maxlength="150"
                           required>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="description">
                        Job Description
                    </label>
                    <textarea id="description" name="description"
                              class="form-control" rows="5"
                              required></textarea>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="location">Location</label>
                    <input type="text" id="location" name="location"
                           class="form-control" maxlength="150"
                           required>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="categoryId">
                        Category
                    </label>
                    <select id="categoryId" name="categoryId"
                            class="form-select" required>
                        <option value="">Select a category</option>
                        <option value="1">Java Development</option>
                        <option value="2">Web Development</option>
                        <option value="3">Data Analytics</option>
                        <option value="4">Software Testing</option>
                        <option value="5">Cloud Computing</option>
                    </select>
                </div>

                <div class="mb-3">
                    <label class="form-label" for="jobType">Job Type</label>
                    <select id="jobType" name="jobType"
                            class="form-select" required>
                        <option value="FULL_TIME">Full Time</option>
                        <option value="PART_TIME">Part Time</option>
                        <option value="CONTRACT">Contract</option>
                        <option value="INTERNSHIP">Internship</option>
                    </select>
                </div>

                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label class="form-label" for="salaryMin">
                            Minimum Salary (₹ per year)
                        </label>
                        <input type="number" id="salaryMin"
                               name="salaryMin" class="form-control"
                               min="0" step="0.01" required>
                    </div>

                    <div class="col-md-6 mb-3">
                        <label class="form-label" for="salaryMax">
                            Maximum Salary (₹ per year)
                        </label>
                        <input type="number" id="salaryMax"
                               name="salaryMax" class="form-control"
                               min="0" step="0.01" required>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary">
                    Publish Job
                </button>

                <a href="${pageContext.request.contextPath}/recruiter-dashboard.jsp"
                   class="btn btn-secondary">
                    Cancel
                </a>

            </form>

        </div>
    </div>
</div>

</body>
</html>
