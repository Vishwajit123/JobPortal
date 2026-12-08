
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Edit Job - JobPortal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container py-5">
    <div class="card shadow-sm mx-auto" style="max-width: 800px;">
        <div class="card-header bg-primary text-white">
            <h3 class="mb-0">Edit Job Details</h3>
        </div>

        <div class="card-body">

            <c:if test="${not empty error}">
                <div class="alert alert-danger">
                    <c:out value="${error}"/>
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/update-job"
                  method="post">

                <input type="hidden" name="jobId"
                       value="${job.jobId}">

                <div class="mb-3">
                    <label for="title" class="form-label">Job Title</label>
                    <input type="text" class="form-control"
                           id="title" name="title"
                           value="<c:out value='${job.title}'/>"
                           maxlength="200" required>
                </div>

                <div class="mb-3">
                    <label for="description" class="form-label">
                        Job Description
                    </label>
                    <textarea class="form-control"
                              id="description" name="description"
                              rows="5" required><c:out value="${job.description}"/></textarea>
                </div>

                <div class="mb-3">
                    <label for="location" class="form-label">Location</label>
                    <input type="text" class="form-control"
                           id="location" name="location"
                           value="<c:out value='${job.location}'/>"
                           maxlength="200" required>
                </div>

                <div class="mb-3">
                    <label for="jobType" class="form-label">Job Type</label>
                    <select class="form-select" id="jobType"
                            name="jobType" required>
                        <option value="FULL_TIME"
                            ${job.jobType == 'FULL_TIME' ? 'selected' : ''}>
                            Full Time
                        </option>
                        <option value="PART_TIME"
                            ${job.jobType == 'PART_TIME' ? 'selected' : ''}>
                            Part Time
                        </option>
                        <option value="INTERNSHIP"
                            ${job.jobType == 'INTERNSHIP' ? 'selected' : ''}>
                            Internship
                        </option>
                        <option value="CONTRACT"
                            ${job.jobType == 'CONTRACT' ? 'selected' : ''}>
                            Contract
                        </option>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="categoryId" class="form-label">
                        Category ID
                    </label>
                    <input type="number" class="form-control"
                           id="categoryId" name="categoryId"
                           value="${job.categoryId}"
                           min="1" required>
                </div>

                <div class="row">
                    <div class="col-md-6 mb-3">
                        <label for="salaryMin" class="form-label">
                            Minimum Salary (₹)
                        </label>
                        <input type="number" class="form-control"
                               id="salaryMin" name="salaryMin"
                               value="${job.salaryMin}"
                               min="0" step="0.01">
                    </div>

                    <div class="col-md-6 mb-3">
                        <label for="salaryMax" class="form-label">
                            Maximum Salary (₹)
                        </label>
                        <input type="number" class="form-control"
                               id="salaryMax" name="salaryMax"
                               value="${job.salaryMax}"
                               min="0" step="0.01">
                    </div>
                </div>

                <div class="mb-3">
                    <label class="form-label">Current Status</label>
                    <input type="text" class="form-control"
                           value="${job.status}" readonly>
                </div>

                <div class="d-flex gap-2">
                    <button type="submit" class="btn btn-primary">
                        Save Changes
                    </button>

                    <a href="${pageContext.request.contextPath}/my-jobs"
                       class="btn btn-secondary">
                        Cancel
                    </a>
                </div>

            </form>
        </div>
    </div>
</div>

</body>
</html>
