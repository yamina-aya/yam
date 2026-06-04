<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Admin · Sponsored Projects</title>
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
            <a href="${pageContext.request.contextPath}/admin/sponsorships" class="nav-link active">Sponsored Projects</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/admin/reclamations" class="nav-link">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
           
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>Admin · Sponsored Projects</h1>
                    <p class="subtitle">View all sponsorship requests and cancel any sponsorship.</p>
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
                <c:when test="${empty sponsorships}">
                    <p class="empty">No sponsorship records found.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table">
                            <thead>
                            <tr>
                                <th>Created at</th>
                                <th>Project</th>
                                <th>Sponsor</th>
                                <th>Owners</th>
                                <th>Status</th>
                                <th>Amount</th>
                                <th>Message</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${sponsorships}">
                                <tr>
                                    <td><c:out value="${item.createdAt}" /></td>
                                    <td>
                                        <a class="button secondary" href="${pageContext.request.contextPath}/admin/projects?projectId=${item.projectId}">View details</a>
                                        <div class="small"><strong><c:out value="${item.projectTitle}" /></strong></div>
                                        <div class="small"><c:out value="${item.projectType}" /> / <c:out value="${item.projectCategory}" /></div>
                                    </td>
                                    <td><c:out value="${item.sponsorUsername}" /></td>
                                    <td><c:out value="${item.ownerUsernames}" /></td>
                                    <td><span class="badge"><c:out value="${item.status}" /></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty item.offeredAmount}">
                                                <fmt:formatNumber value="${item.offeredAmount}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                                            </c:when>
                                            <c:otherwise>-</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><c:out value="${item.message}" /></td>
                                    <td>
                                        <c:if test="${item.status ne 'CANCELLED'}">
                                            <form method="post" action="${pageContext.request.contextPath}/admin/sponsorships"
                                                  onsubmit="return confirm('Cancel this sponsorship request?');">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                <input type="hidden" name="requestId" value="${item.id}" />
                                                <button type="submit">Cancel sponsorship</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${item.status eq 'CANCELLED'}">
                                            <span class="small">Already cancelled</span>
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
