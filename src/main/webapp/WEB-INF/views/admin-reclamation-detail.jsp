<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin · Complaint Detail</title>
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
            <a href="${pageContext.request.contextPath}/admin/projects" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/admin/reclamations" class="nav-link active">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
           
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>Admin · Complaint Detail</h1>
                    <p class="subtitle">Review details and send an admin answer.</p>
                </div>
                <a class="button secondary" href="${pageContext.request.contextPath}/admin/reclamations">Back to complaints</a>
            </div>

            <c:if test="${not empty errors}">
                <div class="error">
                    <ul>
                        <c:forEach var="error" items="${errors}">
                            <li><c:out value="${error}" /></li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>

            <div class="table-wrapper">
                <table class="project-table">
                    <tbody>
                    <tr><th>ID</th><td><c:out value="${reclamation.id}" /></td></tr>
                    <tr><th>Created at</th><td><c:out value="${reclamation.createdAt}" /></td></tr>
                    <tr><th>Created by</th><td><c:out value="${reclamation.ownerUsername}" /></td></tr>
                    <tr><th>Category</th><td><c:out value="${reclamation.category}" /></td></tr>
                    <tr><th>Target type</th><td><c:out value="${reclamation.targetType}" /></td></tr>
                    <tr><th>Target user</th><td><c:out value="${reclamation.targetUsername}" /></td></tr>
                    <tr><th>Target project</th><td><c:out value="${reclamation.targetProjectTitle}" /></td></tr>
                    <tr><th>Title</th><td><c:out value="${reclamation.title}" /></td></tr>
                    <tr><th>Description</th><td><c:out value="${reclamation.description}" /></td></tr>
                    <tr><th>Current status</th><td><span class="badge"><c:out value="${reclamation.status}" /></span></td></tr>
                    <tr><th>Current reply</th><td><c:out value="${reclamation.adminReply}" /></td></tr>
                    <tr><th>Replied at</th><td><c:out value="${reclamation.repliedAt}" /></td></tr>
                    </tbody>
                </table>
            </div>

            <form method="post" action="${pageContext.request.contextPath}/admin/reclamations">
                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                <input type="hidden" name="reclamationId" value="${reclamation.id}" />
                <div class="row" style="margin-top: 1rem;">
                    <label for="status">Set status</label>
                    <select id="status" name="status" required>
                        <option value="IN_PROGRESS" <c:if test="${reclamation.status eq 'IN_PROGRESS'}">selected</c:if>>IN_PROGRESS</option>
                        <option value="RESOLVED" <c:if test="${reclamation.status eq 'RESOLVED'}">selected</c:if>>RESOLVED</option>
                        <option value="REJECTED" <c:if test="${reclamation.status eq 'REJECTED'}">selected</c:if>>REJECTED</option>
                    </select>
                </div>
                <div class="row" style="margin-top: 1rem;">
                    <label for="adminReply">Admin reply</label>
                    <textarea id="adminReply" name="adminReply" rows="8" maxlength="5000" required><c:out value="${reclamation.adminReply}" /></textarea>
                </div>
                <div class="actions" style="margin-top: 1rem;">
                    <button type="submit">Save reply</button>
                </div>
            </form>
        </section>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
