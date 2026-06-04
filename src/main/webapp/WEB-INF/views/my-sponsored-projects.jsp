<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>My Sponsored Projects</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/sponsor.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="dashboard-layout">
    <aside id="sidebar" class="sidebar expanded">
        <button id="sidebarToggle" type="button" class="sidebar-toggle" aria-expanded="true" aria-controls="sidebarNav">
            ☰
        </button>
        <nav id="sidebarNav" class="sidebar-nav">
             <a href="${pageContext.request.contextPath}/sponsor/dashboard" class="nav-link">Sponsor Dashboard</a>
                    <a href="${pageContext.request.contextPath}/sponsor/mine" class="nav-link active">My Sponsored Projects</a>
                    <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                    <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>My Sponsored / Requested Projects</h1>
                    <p class="subtitle">Track all your sponsorship requests and confirmed sponsorships.</p>
                </div>
            </div>

            <c:if test="${param.updated eq '1'}">
                <p class="success">Invite response sent successfully.</p>
            </c:if>
            <c:if test="${param.updated eq '0'}">
                <div class="error">
                    <p>Unable to update invite response.</p>
                </div>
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

            <form method="get" action="${pageContext.request.contextPath}/sponsor/mine" class="filters">
                <div class="grid four-col">
                    <div class="row">
                        <label for="state">Filter by state</label>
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
                    <button type="submit">Apply filter</button>
                    <a class="button secondary" href="${pageContext.request.contextPath}/sponsor/mine">Reset</a>
                </div>
            </form>

            <c:choose>
                <c:when test="${empty sponsoredProjects}">
                    <p class="empty">No sponsorship requests found for this filter.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table">
                            <thead>
                            <tr>
                                <th>Requested at</th>
                                <th>Project</th>
                                <th>Owners</th>
                                <th>Type</th>
                                <th>Project status</th>
                                <th>Request status</th>
                                <th>Target date</th>
                                <th>Offered amount</th>
                                <th>Message</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${sponsoredProjects}">
                                <tr>
                                    <td><c:out value="${item.createdAt}" /></td>
                                    <td>
                                        <strong><c:out value="${item.projectTitle}" /></strong>
                                        <div class="small"><c:out value="${item.projectType}" /> / <c:out value="${item.projectCategory}" /></div>
                                    </td>
                                    <td><c:out value="${item.ownerUsernames}" /></td>
                                    <td><c:out value="${item.requestType}" /></td>
                                    <td><span class="badge"><c:out value="${item.projectStatus}" /></span></td>
                                    <td><span class="status-chip"><c:out value="${item.status}" /></span></td>
                                    <td><c:out value="${item.targetDate}" /></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty item.offeredAmount}">
                                                <fmt:formatNumber value="${item.offeredAmount}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                                            </c:when>
                                            <c:otherwise>-</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty item.message}">
                                                <c:out value="${item.message}" />
                                            </c:when>
                                            <c:otherwise><span class="small">No message</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${item.requestType eq 'OWNER_INVITE' and item.status eq 'REQUESTED'}">
                                                <div class="actions">
                                                    <form method="post" action="${pageContext.request.contextPath}/sponsor/mine" style="display:inline-block;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="requestId" value="${item.id}" />
                                                        <input type="hidden" name="action" value="CONFIRMED" />
                                                        <button type="submit">Agree</button>
                                                    </form>
                                                    <form method="post" action="${pageContext.request.contextPath}/sponsor/mine" style="display:inline-block;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="requestId" value="${item.id}" />
                                                        <input type="hidden" name="action" value="DECLINED" />
                                                        <button type="submit" class="secondary">Disagree</button>
                                                    </form>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="small">No action</span>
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
</main>
<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
