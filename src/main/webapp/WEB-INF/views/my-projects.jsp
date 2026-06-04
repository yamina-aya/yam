<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>My Projects</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">
            ☰
        </button>
        <nav id="sidebarNav" class="sidebar-nav">
          
             <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link">All Projects</a>
                    <a href="${pageContext.request.contextPath}/project/mine" class="nav-link active">My Projects</a>
                    <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link">My Requests</a>
                    <a href="${pageContext.request.contextPath}/project/create" class="nav-link">Create Project</a>
                      <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                       <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>My Projects</h1>
                    <p class="subtitle">Projects where you are one of the owners.</p>
                </div>
            </div>

            <c:if test="${not empty param.success}">
                <div class="success"><c:out value="${param.success}" /></div>
            </c:if>

            <c:if test="${not empty param.error}">
                <div class="error"><c:out value="${param.error}" /></div>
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

            <details class="filter-panel" <c:if test="${filterExpanded}">open</c:if>>
                <summary>Filters</summary>
                <form method="get" action="${pageContext.request.contextPath}/project/mine" class="filters">
                    <div class="grid four-col">
                        <div class="row">
                            <label for="name">Project name</label>
                            <input id="name" name="name" type="text" maxlength="150" value="${fn:escapeXml(name)}" />
                        </div>
                        <div class="row">
                            <label for="type">Type</label>
                            <input id="type" name="type" type="text" maxlength="80" value="${fn:escapeXml(type)}" />
                        </div>
                        <div class="row">
                            <label for="state">State</label>
                            <select id="state" name="state">
                                <c:forEach var="stateOption" items="${stateOptions}">
                                    <option value="${stateOption}" <c:if test="${state eq stateOption}">selected</c:if>>
                                        <c:out value="${stateOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="actions">
                        <button type="submit">Apply filters</button>
                        <a class="button secondary" href="${pageContext.request.contextPath}/project/mine">Reset</a>
                    </div>
                </form>
            </details>

            <c:choose>
                <c:when test="${empty projects}">
                    <p class="empty">You do not have any projects yet.</p>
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
                                <th>Actions</th>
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
                                        <a class="button link-button" href="${pageContext.request.contextPath}/project/details?id=${project.id}">View details</a>
                                        <a class="button secondary" href="${pageContext.request.contextPath}/project/edit?projectId=${project.id}">Edit</a>
                                        <form method="post" action="${pageContext.request.contextPath}/project/mine"
                                              style="display:inline-block;"
                                              onsubmit="return confirm('Permanently delete this project and associated requests? This action cannot be undone.');">
                                            <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                            <input type="hidden" name="action" value="DELETE" />
                                            <input type="hidden" name="projectId" value="${project.id}" />
                                            <button type="submit" class="button secondary">Delete</button>
                                        </form>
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
