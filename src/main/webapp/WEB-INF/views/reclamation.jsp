<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>My Complaints</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/reclamation.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">
            ☰
        </button>
        <nav id="sidebarNav" class="sidebar-nav">
            <c:choose>
                <c:when test="${isSponsor}">
                     <a href="${pageContext.request.contextPath}/sponsor/dashboard" class="nav-link">Sponsor Dashboard</a>
                    <a href="${pageContext.request.contextPath}/sponsor/mine" class="nav-link">My Sponsored Projects</a>
                    <a href="${pageContext.request.contextPath}/reclamation" class="nav-link active">Complaints</a>
                    <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
                      
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link">All Projects</a>
                    <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
                    <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link">My Requests</a>
                    <a href="${pageContext.request.contextPath}/project/create" class="nav-link">Create Project</a>
                      <a href="${pageContext.request.contextPath}/reclamation" class="nav-link active">Complaints</a>
                       <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
                </c:otherwise>
            </c:choose>
           
        </nav>
    </aside>
    <section class="dashboard-container">
    <section class="reclamation-card">
        <div class="page-header">
            <div>
                <h1>Complaint</h1>
                <p class="subtitle">Submit complaints about user behavior, sponsors, project owners, project issues, app functionality, or community conduct.</p>
            </div>
           
        </div>

        <c:if test="${param.created eq '1'}">
            <p class="success">Complaint submitted successfully. Admin reply will appear here later.</p>
        </c:if>

        <c:if test="${not empty errors}">
            <div class="error">
                <p>Please fix the following:</p>
                <ul>
                    <c:forEach var="error" items="${errors}">
                        <li><c:out value="${error}" /></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/reclamation" autocomplete="off" novalidate>
            <input type="hidden" name="csrfToken" value="${csrfToken}" />

            <fieldset class="form-section">
                <legend>Complaint details</legend>

                <div class="grid two-col">
                    <div class="row">
                        <label for="category">Category</label>
                        <select id="category" name="category" required>
                            <option value="" <c:if test="${empty category}">selected</c:if>>Select category</option>
                            <option value="USER_BEHAVIOR" <c:if test="${category eq 'USER_BEHAVIOR'}">selected</c:if>>User behavior</option>
                            <option value="SPONSOR_ISSUE" <c:if test="${category eq 'SPONSOR_ISSUE'}">selected</c:if>>Sponsor issue</option>
                            <option value="PROJECT_OWNER_ISSUE" <c:if test="${category eq 'PROJECT_OWNER_ISSUE'}">selected</c:if>>Project owner issue</option>
                            <option value="PROJECT_ISSUE" <c:if test="${category eq 'PROJECT_ISSUE'}">selected</c:if>>Project issue</option>
                            <option value="APP_FUNCTIONALITY" <c:if test="${category eq 'APP_FUNCTIONALITY'}">selected</c:if>>App functionality</option>
                            <option value="COMMUNITY_CONDUCT" <c:if test="${category eq 'COMMUNITY_CONDUCT'}">selected</c:if>>Community conduct</option>
                            <option value="PAYMENT_ISSUE" <c:if test="${category eq 'PAYMENT_ISSUE'}">selected</c:if>>Payment issue</option>
                            <option value="OTHER" <c:if test="${category eq 'OTHER'}">selected</c:if>>Other</option>
                        </select>
                    </div>

                    <div class="row">
                        <label for="targetType">Concerned side</label>
                        <select id="targetType" name="targetType" required>
                            <option value="" <c:if test="${empty targetType}">selected</c:if>>Select side</option>
                            <option value="USER" <c:if test="${targetType eq 'USER'}">selected</c:if>>User (owner or sponsor)</option>
                            <option value="PROJECT" <c:if test="${targetType eq 'PROJECT'}">selected</c:if>>Project</option>
                            <option value="APPLICATION" <c:if test="${targetType eq 'APPLICATION'}">selected</c:if>>Application functionality</option>
                            <option value="COMMUNITY" <c:if test="${targetType eq 'COMMUNITY'}">selected</c:if>>Community</option>
                            <option value="OTHER" <c:if test="${targetType eq 'OTHER'}">selected</c:if>>Other</option>
                        </select>
                    </div>
                </div>

                <div class="grid two-col">
                    <div class="row">
                        <label for="targetUsername">Target username (if concerned side = User)</label>
                        <input id="targetUsername" name="targetUsername" type="text" maxlength="50"
                               value="${fn:escapeXml(targetUsername)}" />
                    </div>
                    <div class="row">
                        <label for="targetProjectTitle">Target project title (if concerned side = Project)</label>
                        <input id="targetProjectTitle" name="targetProjectTitle" type="text" maxlength="150"
                               value="${fn:escapeXml(targetProjectTitle)}" />
                    </div>
                </div>

                <div class="row">
                    <label for="title">Title</label>
                    <input id="title" name="title" type="text" maxlength="150" required
                           value="${fn:escapeXml(title)}" />
                </div>

                <div class="row">
                    <label for="description">Description</label>
                    <textarea id="description" name="description" rows="7" maxlength="5000" required><c:out value="${description}" /></textarea>
                </div>
            </fieldset>

            <div class="actions">
                <button type="submit">Submit complaint</button>
            </div>
        </form>

        <section class="history">
            <h2>My complaints</h2>
            <c:choose>
                <c:when test="${empty reclamations}">
                    <p class="empty">No complaints submitted yet.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table>
                            <thead>
                            <tr>
                                <th>Created at</th>
                                <th>Category</th>
                                <th>Concerned side</th>
                                <th>Title</th>
                                <th>Status</th>
                                <th>Admin reply</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${reclamations}">
                                <tr>
                                    <td><c:out value="${item.createdAt}" /></td>
                                    <td><c:out value="${item.category}" /></td>
                                    <td><c:out value="${item.targetType}" /></td>
                                    <td><c:out value="${item.title}" /></td>
                                    <td><span class="status"><c:out value="${item.status}" /></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty item.adminReply}">
                                                <c:out value="${item.adminReply}" />
                                            </c:when>
                                            <c:otherwise>
                                                <span class="pending">Pending admin response</span>
                                            </c:otherwise>
                                        </c:choose>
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
    </section>
</main>
<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
