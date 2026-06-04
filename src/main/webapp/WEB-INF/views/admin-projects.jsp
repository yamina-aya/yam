<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin · Projects</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">☰</button>
        <nav id="sidebarNav" class="sidebar-nav">
         <a href="${pageContext.request.contextPath}/admin/users" class="nav-link">Users</a>
            <a href="${pageContext.request.contextPath}/admin/sponsorships" class="nav-link">Sponsored Projects</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="nav-link active">All Projects</a>
            <a href="${pageContext.request.contextPath}/admin/reclamations" class="nav-link">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>Admin · Projects</h1>
                    <p class="subtitle">Open any project and inspect all internal/hidden project fields.</p>
                </div>
            </div>

            <c:choose>
                <c:when test="${empty projects}">
                    <p class="empty">No projects found.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table compact-table">
                            <thead>
                            <tr>
                                <th>Project name</th>
                                <th>Target date</th>
                                <th>Category</th>
                                <th>Budget</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="project" items="${projects}">
                                <tr>
                                    <td>
                                        <strong><c:out value="${project.title}" /></strong>
                                    </td>
                                    <td><c:out value="${project.targetDate}" /></td>
                                    <td><c:out value="${project.category}" /></td>
                                    <td>
                                        <fmt:formatNumber value="${project.estimatedBudget}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                                        <span class="small"><c:out value="${project.currency}" /></span>
                                    </td>
                                    <td>
                                        <a class="button link-button"
                                           href="${pageContext.request.contextPath}/admin/projects?projectId=${project.id}">
                                            View full details
                                        </a>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
