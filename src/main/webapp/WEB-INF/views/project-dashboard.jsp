<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Projects Dashboard</title>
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
            <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link active">All Projects</a>
            <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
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
                    <h1>Projects Dashboard</h1>
                    <p class="subtitle">Browse and filter all public projects. Private and invite-only projects are excluded.</p>
                </div>
            </div>

            <c:if test="${not empty errors}">
                <div class="error">
                    <p>Please fix the following filters:</p>
                    <ul>
                        <c:forEach var="error" items="${errors}">
                            <li><c:out value="${error}" /></li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>

            <details class="filter-panel" <c:if test="${filterExpanded}">open</c:if>>
                <summary>Filters</summary>
                <form method="get" action="${pageContext.request.contextPath}/project/dashboard" class="filters">
                    <div class="grid four-col">
                        <div class="row">
                            <label for="query">Project name</label>
                            <input id="query" name="query" type="text" maxlength="150" value="${fn:escapeXml(query)}" />
                        </div>
                        <div class="row">
                            <label for="ownerUsername">Owner username</label>
                            <input id="ownerUsername" name="ownerUsername" type="text" maxlength="50" value="${fn:escapeXml(ownerUsername)}" />
                        </div>
                        <div class="row">
                            <label for="projectType">Type</label>
                            <select id="projectType" name="projectType">
                                <option value="">All types</option>
                                <c:forEach var="typeOption" items="${projectTypeOptions}">
                                    <option value="${fn:escapeXml(typeOption)}"
                                            <c:if test="${projectType eq typeOption}">selected</c:if>>
                                        <c:out value="${typeOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row">
                            <label for="projectCategory">Category</label>
                            <select id="projectCategory" name="projectCategory">
                                <option value="">All categories</option>
                                <c:forEach var="categoryOption" items="${projectCategoryOptions}">
                                    <option value="${fn:escapeXml(categoryOption)}"
                                            <c:if test="${projectCategory eq categoryOption}">selected</c:if>>
                                        <c:out value="${categoryOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="grid four-col">
                        <div class="row">
                            <label for="region">Region</label>
                            <select id="region" name="region">
                                <option value="">All regions</option>
                                <c:forEach var="regionOption" items="${regionOptions}">
                                    <option value="${fn:escapeXml(regionOption)}"
                                            <c:if test="${region eq regionOption}">selected</c:if>>
                                        <c:out value="${regionOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row">
                            <label for="status">Status</label>
                            <select id="status" name="status">
                                <option value="">All statuses</option>
                                <c:forEach var="statusOption" items="${statusOptions}">
                                    <option value="${fn:escapeXml(statusOption)}"
                                            <c:if test="${status eq statusOption}">selected</c:if>>
                                        <c:out value="${statusOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row">
                            <label for="budgetMin">Min budget</label>
                            <input id="budgetMin" name="budgetMin" type="number" min="0" step="0.01" value="${fn:escapeXml(budgetMin)}" />
                        </div>
                        <div class="row">
                            <label for="budgetMax">Max budget</label>
                            <input id="budgetMax" name="budgetMax" type="number" min="0" step="0.01" value="${fn:escapeXml(budgetMax)}" />
                        </div>
                    </div>

                    <div class="actions">
                        <button type="submit">Apply filters</button>
                        <a class="button secondary" href="${pageContext.request.contextPath}/project/dashboard">Reset</a>
                    </div>
                </form>
            </details>

            <c:choose>
                <c:when test="${empty projects}">
                    <p class="empty">No public projects match your filters.</p>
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
                                    





<td class="budget-cell"
    data-amount="${project.estimatedBudget}"
    data-currency="${project.currency}">
    <fmt:formatNumber value="${project.estimatedBudget}"
        type="number" minFractionDigits="2" maxFractionDigits="2" />
    <span class="small currency-label">
        <c:out value="${project.currency}" />
    </span>
</td>







                                    <td>
                                        <a class="button link-button"
                                           href="${pageContext.request.contextPath}/project/details?id=${project.id}">
                                            View details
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





















<c:if test="${not empty sessionScope.preferredCurrency 
             and sessionScope.preferredCurrency ne 'AUTO'}">
        
<script>
(function() {
    var target  = '${sessionScope.preferredCurrency}';
    var ctx     = '${pageContext.request.contextPath}';
    var cells   = document.querySelectorAll('.budget-cell');
    var pending = new Map();

    cells.forEach(function(cell) {
        var amount = cell.getAttribute('data-amount');
        var from   = cell.getAttribute('data-currency');
        if (!amount || !from || from === target) return;

        var key = from + '_' + target;
        if (!pending.has(key)) pending.set(key, []);
        pending.get(key).push({ cell: cell, amount: amount });
    });

    pending.forEach(function(items, key) {
        var parts = key.split('_');
        var from  = parts[0];

        fetch(ctx + '/exchange?amount=1&from=' + from + '&to=' + target)
            .then(function(r) { return r.json(); })
            .then(function(data) {
                if (!data.success) return;
                var rate = data.rate;
                items.forEach(function(item) {
                    var converted = (parseFloat(item.amount) * rate).toFixed(2);
                    item.cell.querySelector('.currency-label').textContent = target;
                    item.cell.firstChild.textContent = converted + ' ';
                    item.cell.title = 'Original : ' + parseFloat(item.amount).toFixed(2) + ' ' + from;
                });
            })
            .catch(function() {});
    });
})();
</script>        
        
        
        
             
 








</c:if>









</body>
</html>
