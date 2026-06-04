<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Project Details</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/sponsor.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">☰</button>
        <nav id="sidebarNav" class="sidebar-nav">
            <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
            <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link">My Requests</a>
            <a href="${pageContext.request.contextPath}/project/create" class="nav-link">Create Project</a>
            <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header project-detail-header">
                <div>
                    <h1><c:out value="${project.title}" /></h1>
                    <p class="subtitle">Full project information and visibility settings.</p>
                </div>
                <div class="actions">
                    <a class="button secondary" href="${pageContext.request.contextPath}/project/dashboard">Back to list</a>
                    <c:if test="${ownerOfProject}">
                        <a class="button" href="${pageContext.request.contextPath}/project/edit?projectId=${project.id}">Edit project</a>
                    </c:if>
                </div>
            </div>

            <section class="project-details-grid">
                <div class="detail-item">
                    <span class="label">Owners</span>
                    <span><c:out value="${project.ownerUsernames}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Status</span>
                    <span class="badge"><c:out value="${project.status}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Category</span>
                    <span><c:out value="${project.category}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Type</span>
                    <span><c:out value="${project.type}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Budget</span>
                    <span>
                        <fmt:formatNumber value="${project.estimatedBudget}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                        <c:out value="${project.currency}" />
                    </span>
                </div>
                <div class="detail-item">
                    <span class="label">Target date</span>
                    <span><c:out value="${project.targetDate}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Region</span>
                    <span><c:out value="${project.region}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Funding model</span>
                    <span><c:out value="${project.fundingModel}" /></span>
                </div>
                <div class="detail-item">
                    <span class="label">Visibility</span>
                    <span><c:out value="${project.visibility}" /></span>
                </div>
                <c:if test="${not empty project.minContribution}">
                    <div class="detail-item">
                        <span class="label">Min contribution</span>
                        <span>
                            <fmt:formatNumber value="${project.minContribution}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                            <c:out value="${project.currency}" />
                        </span>
                    </div>
                </c:if>
                <c:if test="${not empty project.maxContribution}">
                    <div class="detail-item">
                        <span class="label">Max contribution</span>
                        <span>
                            <fmt:formatNumber value="${project.maxContribution}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                            <c:out value="${project.currency}" />
                        </span>
                    </div>
                </c:if>
                <c:if test="${not empty project.teamSize}">
                    <div class="detail-item">
                        <span class="label">Team size</span>
                        <span><c:out value="${project.teamSize}" /></span>
                    </div>
                </c:if>
                <div class="detail-item">
                    <span class="label">Shared project</span>
                    <span><c:out value="${project.sharedProject}" /></span>
                </div>
                <c:if test="${not empty project.contactPreference}">
                    <div class="detail-item">
                        <span class="label">Contact preference</span>
                        <span><c:out value="${project.contactPreference}" /></span>
                    </div>
                </c:if>
                <c:if test="${not empty project.websiteUrl}">
                    <div class="detail-item">
                        <span class="label">Website URL</span>
                        <span><c:out value="${project.websiteUrl}" /></span>
                    </div>
                </c:if>
                <c:if test="${not empty project.repositoryUrl}">
                    <div class="detail-item">
                        <span class="label">Repository URL</span>
                        <span><c:out value="${project.repositoryUrl}" /></span>
                    </div>
                </c:if>
            </section>

            <section class="project-description">
                <h2>Description</h2>
                <p><c:out value="${project.description}" /></p>
            </section>

            <c:if test="${not empty project.tags}">
                <section class="project-description">
                    <h2>Tags</h2>
                    <p><c:out value="${project.tags}" /></p>
                </section>
            </c:if>
        </section>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
