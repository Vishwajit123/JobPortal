
<%@ page contentType="text/html;charset=UTF-8"
         language="java"
         isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Notifications - JobPortal</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body class="bg-light">

<div class="container py-5">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2>Notifications</h2>
            <p class="text-muted mb-0">
                Unread notifications:
                <strong><c:out value="${unreadCount}"/></strong>
            </p>
        </div>

       <a href="${pageContext.request.contextPath}/jobseeker/dashboard"
          class="btn btn-secondary">
           Dashboard
       </a>
    </div>

    <c:choose>
        <c:when test="${empty notifications}">
            <div class="alert alert-info">
                You don't have any notifications yet.
            </div>
        </c:when>

        <c:otherwise>
            <div class="list-group">

                <c:forEach var="notification" items="${notifications}">
                    <div class="list-group-item mb-2 rounded
                         ${notification.isRead == 'N' ? 'border-primary' : ''}">

                        <div class="d-flex justify-content-between
                                    align-items-start gap-3">

                            <div>
                                <p class="mb-1">
                                    <c:out value="${notification.message}"/>
                                </p>

                                <small class="text-muted">
                                    <c:out value="${notification.createdAt}"/>
                                </small>
                            </div>

                            <c:choose>
                                <c:when test="${notification.isRead == 'N'}">
                                    <span class="badge bg-primary">
                                        Unread
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span class="badge bg-secondary">
                                        Read
                                    </span>
                                </c:otherwise>
                            </c:choose>

                        </div>

                        <c:if test="${notification.isRead == 'N'}">
                            <form action="${pageContext.request.contextPath}/mark-notification-read"
                                  method="post"
                                  class="mt-2">

                                <input type="hidden"
                                       name="notificationId"
                                       value="${notification.notificationId}">

                                <button type="submit"
                                        class="btn btn-outline-primary btn-sm">
                                    Mark as Read
                                </button>
                            </form>
                        </c:if>

                    </div>
                </c:forEach>

            </div>
        </c:otherwise>
    </c:choose>

</div>

</body>
</html>
