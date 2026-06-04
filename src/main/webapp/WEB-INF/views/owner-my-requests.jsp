<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>My Requests</title>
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
            <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
            <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link active">My Requests</a>
            <a href="${pageContext.request.contextPath}/project/create" class="nav-link">Create Project</a>
            <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                        <a href="${pageContext.request.contextPath}/profile" class="nav-link">Profile</a>
            
           
        </nav>
    </aside>

    <section class="dashboard-container">
        <section class="dashboard-card">
            <div class="page-header">
                <div>
                    <h1>My Requests</h1>
                    <p class="subtitle">Review sponsor requests and accept or decline them.</p>
                </div>
            </div>

            <c:if test="${param.updated eq '1'}">
                <p class="success">Request status updated successfully.</p>
            </c:if>
            <c:if test="${param.updated eq '0'}">
                <div class="error">
                    <p>Unable to update request status. It may already be processed.</p>
                </div>
            </c:if>
            <c:if test="${param.inviteSent eq '1'}">
                <p class="success">Invite sent successfully.</p>
            </c:if>
            <c:if test="${param.inviteSent eq '0'}">
                <div class="error">
                    <p>Unable to send invite. Check sponsor/project and try again.</p>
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

            <form method="get" action="${pageContext.request.contextPath}/owner/requests" class="filters">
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
                    <a class="button secondary" href="${pageContext.request.contextPath}/owner/requests">Reset</a>
                </div>
            </form>

            <section class="project-description">
                <h2>Invite sponsors to invite-only projects</h2>
                <form method="get" action="${pageContext.request.contextPath}/owner/requests" class="filters">
                    <input type="hidden" name="state" value="${state}" />
                    <div class="grid four-col">
                        <div class="row">
                            <label for="sponsorQuery">Search sponsors</label>
                            <input id="sponsorQuery" name="sponsorQuery" type="text" maxlength="80" value="${fn:escapeXml(sponsorQuery)}" />
                        </div>
                    </div>
                    <div class="actions">
                        <button type="submit">Search</button>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${empty inviteProjects}">
                        <p class="empty">Create at least one invite-only project to send invites.</p>
                    </c:when>
                    <c:when test="${empty sponsors}">
                        <p class="empty">No sponsors found.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="table-wrapper">
                            <table class="project-table">
                                <thead>
                                <tr>
                                    <th>Sponsor</th>
                                    <th>Invite</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="sponsor" items="${sponsors}">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${sponsor.username}" /></strong>
                                            <div class="small"><c:out value="${sponsor.firstName}" /> <c:out value="${sponsor.lastName}" /></div>
                                        </td>
                                        <td>
                                            <form method="post" action="${pageContext.request.contextPath}/owner/requests">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                <input type="hidden" name="formType" value="invite" />
                                                <input type="hidden" name="sponsorUserId" value="${sponsor.id}" />
                                                <div class="row">
                                                    <select name="projectId" required>
                                                        <option value="">Select project</option>
                                                        <c:forEach var="project" items="${inviteProjects}">
                                                            <option value="${project.id}"><c:out value="${project.title}" /></option>
                                                        </c:forEach>
                                                    </select>
                                                </div>
                                                <div class="row">
                                                    <input name="inviteMessage" type="text" maxlength="5000" placeholder="Message (optional)" />
                                                </div>
                                                <button type="submit">Send invite</button>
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

            <c:choose>
                <c:when test="${empty ownerRequests}">
                    <p class="empty">No requests found for this filter.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrapper">
                        <table class="project-table">
                            <thead>
                            <tr>
                                <th>Requested at</th>
                                <th>Project</th>
                                <th>Sponsor</th>
                                <th>Type</th>
                                <th>Project status</th>
                                <th>Request status</th>
                                <th>Offered amount</th>
                                <th>Message</th>
                                <th>Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="item" items="${ownerRequests}">
                                <tr>
                                    <td><c:out value="${item.createdAt}" /></td>
                                    <td>
                                        <strong><c:out value="${item.projectTitle}" /></strong>
                                        <div class="small"><c:out value="${item.projectType}" /> / <c:out value="${item.projectCategory}" /></div>
                                    </td>
                                    <td><c:out value="${item.sponsorUsername}" /></td>
                                    <td><c:out value="${item.requestType}" /></td>
                                    <td><span class="badge"><c:out value="${item.projectStatus}" /></span></td>
                                    <td><span class="status-chip"><c:out value="${item.status}" /></span></td>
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
                                            <c:when test="${item.status eq 'REQUESTED' and item.requestType eq 'SPONSOR_REQUEST'}">
                                                <div class="actions">
                                                    <form method="post" action="${pageContext.request.contextPath}/owner/requests" style="display:inline-block;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="requestId" value="${item.id}" />
                                                        <input type="hidden" name="action" value="CONFIRMED" />
                                                        <button type="submit">Agree</button>
                                                    </form>
                                                    <form method="post" action="${pageContext.request.contextPath}/owner/requests" style="display:inline-block;">
                                                        <input type="hidden" name="csrfToken" value="${csrfToken}" />
                                                        <input type="hidden" name="requestId" value="${item.id}" />
                                                        <input type="hidden" name="action" value="DECLINED" />
                                                        <button type="submit" class="secondary">Disagree</button>
                                                    </form>
                                                </div>
                                            </c:when>
                                            <c:when test="${item.status eq 'REQUESTED' and item.requestType eq 'OWNER_INVITE'}">
                                                <span class="small">Waiting sponsor reply</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="small">Already processed</span>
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
