<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin · Users</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">☰</button>
        <nav id="sidebarNav" class="sidebar-nav">
           <a href="${pageContext.request.contextPath}/admin/users" class="nav-link active">Users</a>
            <a href="${pageContext.request.contextPath}/admin/sponsorships" class="nav-link">Sponsored Projects</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/admin/reclamations" class="nav-link">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
           
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>Admin · Users Management</h1>
                    <p class="subtitle">View all users, block/unblock them, or delete accounts.</p>
                </div>
            </div>

            <c:if test="${not empty param.success}">
                <div class="success"><c:out value="${param.success}" /></div>
            </c:if>

            <c:if test="${not empty errors}">
                <div class="error">
                    <ul>
                        <c:forEach var="error" items="${errors}">
                            <li><c:out value="${error}" /></li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>

            <c:choose>
                <c:when test="${empty users}">
                    <p class="empty">No users found.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>User</th>
                                <th>Contact</th>
                                <th>Role</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="user" items="${users}">
                                <tr>
                                    <td><c:out value="${user.id}" /></td>
                                    <td>
                                        <strong><c:out value="${user.username}" /></strong>
                                        <div class="small"><c:out value="${user.firstName}" /> <c:out value="${user.lastName}" /></div>
                                    </td>
                                    <td>
                                        <div><c:out value="${user.email}" /></div>
                                        <div class="small"><c:out value="${user.phoneNumber}" /></div>
                                    </td>
                                    <td><span class="badge"><c:out value="${user.role}" /></span></td>
                                    <td><span class="badge"><c:out value="${user.status}" /></span></td>
                                    <td>
                                        <c:if test="${user.role ne 'ADMIN'}">
                                            <div class="actions">
                                                <c:if test="${user.status ne 'BLOCKED'}">
                                                    <form method="post" action="${pageContext.request.contextPath}/admin/users">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="action" value="BLOCK" />
                                                        <input type="hidden" name="targetUserId" value="${user.id}" />
                                                        <button type="submit">Block</button>
                                                    </form>
                                                </c:if>
                                                <c:if test="${user.status eq 'BLOCKED'}">
                                                    <form method="post" action="${pageContext.request.contextPath}/admin/users">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="action" value="UNBLOCK" />
                                                        <input type="hidden" name="targetUserId" value="${user.id}" />
                                                        <button type="submit">Unblock</button>
                                                    </form>
                                                </c:if>
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users"
                                                      onsubmit="return confirm('Delete this account permanently?');">
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                    <input type="hidden" name="action" value="DELETE" />
                                                    <input type="hidden" name="targetUserId" value="${user.id}" />
                                                    <button type="submit" class="button secondary">Delete</button>
                                                </form>
                                            </div>
                                        </c:if>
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
