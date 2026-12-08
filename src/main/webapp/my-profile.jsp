
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>My Profile - Job Portal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container py-5">

    <div class="card shadow-sm mx-auto p-4" style="max-width: 750px;">

        <h2 class="mb-2">My Profile</h2>
        <p class="text-muted mb-4">
            Manage your personal and professional information.
        </p>

        <!-- Profile update message -->
        <c:if test="${param.updated == 'success'}">
            <div class="alert alert-success">
                Your profile has been updated successfully!
            </div>
        </c:if>

        <!-- Resume upload messages -->
        <c:if test="${param.resume == 'success'}">
            <div class="alert alert-success">
                Resume uploaded successfully!
            </div>
        </c:if>

        <c:if test="${param.resumeError == 'empty'}">
            <div class="alert alert-warning">
                Please select a PDF resume to upload.
            </div>
        </c:if>

        <c:if test="${param.resumeError == 'type'}">
            <div class="alert alert-danger">
                Only PDF files are allowed.
            </div>
        </c:if>

        <c:if test="${param.resumeError == 'invalid'}">
            <div class="alert alert-danger">
                The selected file does not have a valid PDF signature.
            </div>
        </c:if>

        <!-- Personal and professional profile form -->
        <form action="${pageContext.request.contextPath}/my-profile"
              method="post">

            <h5 class="mb-3">Personal Information</h5>

            <div class="mb-3">
                <label for="fullName" class="form-label">Full Name</label>
                <input type="text"
                       id="fullName"
                       name="fullName"
                       class="form-control"
                       value="<c:out value='${profile.fullName}'/>"
                       maxlength="150"
                       required>
            </div>

            <div class="mb-3">
                <label for="email" class="form-label">Email Address</label>
                <input type="email"
                       id="email"
                       name="email"
                       class="form-control"
                       value="<c:out value='${profile.email}'/>"
                       maxlength="150"
                       required>
            </div>

            <div class="mb-4">
                <label for="phone" class="form-label">Phone Number</label>
                <input type="tel"
                       id="phone"
                       name="phone"
                       class="form-control"
                       value="<c:out value='${profile.phone}'/>"
                       maxlength="20"
                       placeholder="Enter your phone number">
            </div>

            <hr>

            <h5 class="mb-3">Professional Information</h5>

            <div class="mb-3">
                <label for="skills" class="form-label">Skills</label>
                <textarea id="skills"
                          name="skills"
                          class="form-control"
                          rows="3"
                          maxlength="1000"
                          placeholder="Java, SQL, HTML, CSS, Spring Boot"><c:out value="${profile.skills}"/></textarea>
                <div class="form-text">
                    Enter your skills separated by commas.
                </div>
            </div>

            <div class="mb-3">
                <label for="education" class="form-label">Education</label>
                <textarea id="education"
                          name="education"
                          class="form-control"
                          rows="2"
                          maxlength="500"
                          placeholder="Degree, college, graduation year"><c:out value="${profile.education}"/></textarea>
            </div>

            <div class="mb-3">
                <label for="experienceYears" class="form-label">
                    Years of Experience
                </label>
                <input type="number"
                       id="experienceYears"
                       name="experienceYears"
                       class="form-control"
                       value="${profile.experienceYears}"
                       min="0"
                       max="999.9"
                       step="0.1"
                       required>
                <div class="form-text">
                    Enter 0 if you are a fresher.
                </div>
            </div>

            <div class="mb-4">
                <label for="experienceDetails" class="form-label">
                    Experience / Project Details
                </label>
                <textarea id="experienceDetails"
                          name="experienceDetails"
                          class="form-control"
                          rows="4"
                          maxlength="2000"
                          placeholder="Describe your work experience, internships, or projects"><c:out value="${profile.experienceDetails}"/></textarea>
            </div>

            <div class="d-flex flex-wrap gap-2">
                <button type="submit" class="btn btn-primary">
                    Save Profile
                </button>

                <a href="${pageContext.request.contextPath}/jobseeker/dashboard"
                   class="btn btn-secondary">
                    Back to Dashboard
                </a>
            </div>

        </form>

        <hr class="my-4">

        <!-- Separate resume upload form: do not nest inside the profile form -->
        <h5 class="mb-3">Resume</h5>

        <c:if test="${not empty profile.resumeFileName}">
            <div class="alert alert-info">
                <strong>Current resume:</strong>
                <c:out value="${profile.resumeFileName}"/>

                <div class="mt-2">
                    <a href="${pageContext.request.contextPath}/download-resume"
                       class="btn btn-outline-primary btn-sm">
                        Download Resume
                    </a>
                </div>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/upload-resume"
              method="post"
              enctype="multipart/form-data">

            <div class="mb-3">
                <label for="resume" class="form-label">
                    Select Resume (PDF only, maximum 5 MB)
                </label>

                <input type="file"
                       id="resume"
                       name="resume"
                       class="form-control"
                       accept=".pdf,application/pdf"
                       required>

                <div class="form-text">
                    Upload a new PDF to add or replace your resume.
                </div>
            </div>

            <button type="submit" class="btn btn-success">
                Upload Resume
            </button>

        </form>

    </div>

</div>

</body>
</html>
