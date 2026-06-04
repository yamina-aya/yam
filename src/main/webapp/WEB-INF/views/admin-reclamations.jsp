<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin · Complaints</title>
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
                    <h1>Admin · Complaints</h1>
                    <p class="subtitle">Read all complaints and open each complaint to answer it.</p>
                </div>
            </div>

            <c:if test="${not empty param.success}">
                <div class="success"><c:out value="${param.success}" /></div>
            </c:if>

            <c:choose>
                <c:when test="${empty reclamations}">
                    <p class="empty">No complaints found.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table">
                            <thead>
                            <tr>
                                <th>Created at</th>
                                <th>Owner</th>
                                <th>Category</th>
                                <th>Target</th>
                                <th>Title</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${reclamations}">
                                <tr>
                                    <td><c:out value="${item.createdAt}" /></td>
                                    <td><c:out value="${item.ownerUsername}" /></td>
                                    <td><c:out value="${item.category}" /></td>
                                    <td>
                                        <div><c:out value="${item.targetType}" /></div>
                                        <div class="small">
                                            <c:if test="${not empty item.targetUsername}">User: <c:out value="${item.targetUsername}" /></c:if>
                                            <c:if test="${not empty item.targetProjectTitle}">Project: <c:out value="${item.targetProjectTitle}" /></c:if>
                                        </div>
                                    </td>
                                    <td><c:out value="${item.title}" /></td>
                                    <td><span class="badge"><c:out value="${item.status}" /></span></td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/admin/reclamations?reclamationId=${item.id}">Open & reply</a>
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
