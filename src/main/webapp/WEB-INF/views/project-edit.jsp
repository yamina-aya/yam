<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Edit Project</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-create.css" />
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
        <section class="project-card">
            <div class="page-header">
                <div class="page-header-text">
                    <h1>Edit Project</h1>
                    <p class="subtitle">Update your project details.</p>
                </div>
                <a class="button secondary" href="${pageContext.request.contextPath}/project/mine">Back to my projects</a>
            </div>

            <c:if test="${param.updated eq '1'}">
                <p class="success">Project updated successfully.</p>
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

            <form method="post" action="${pageContext.request.contextPath}/project/edit" autocomplete="off" novalidate>
                <input type="hidden" name="csrfToken" value="${csrfToken}" />
                <input type="hidden" name="projectId" value="${projectId}" />

                <fieldset class="form-section">
                    <legend>Project Information</legend>

                    <div class="grid two-col">
                        <div class="row">
                            <label for="projectName">Project name</label>
                            <input id="projectName" name="projectName" type="text" maxlength="150" required
                                   value="${fn:escapeXml(projectName)}" />
                        </div>
                        <div class="row">
                            <label for="owner">Owner</label>
                            <input id="owner" type="text" readonly class="readonly" value="${fn:escapeXml(ownerUsername)}" />
                        </div>
                    </div>

                    <div class="row">
                        <label for="projectDescription">Project description</label>
                        <textarea id="projectDescription" name="projectDescription" rows="5" maxlength="5000" required><c:out value="${projectDescription}" /></textarea>
                    </div>

                    <div class="grid three-col">
                        <div class="row">
                            <label for="projectType">Type</label>
                            <select id="projectType" name="projectType" required>
                                <option value="" <c:if test="${empty projectType}">selected</c:if>>Select type</option>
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
                            <select id="projectCategory" name="projectCategory" required>
                                <option value="" <c:if test="${empty projectCategory}">selected</c:if>>Select category</option>
                                <c:forEach var="categoryOption" items="${projectCategoryOptions}">
                                    <option value="${fn:escapeXml(categoryOption)}"
                                            <c:if test="${projectCategory eq categoryOption}">selected</c:if>>
                                        <c:out value="${categoryOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row">
                            <label for="region">Region (Wilaya)</label>
                            <select id="region" name="region" required>
                                <option value="" <c:if test="${empty region}">selected</c:if>>Select wilaya</option>
                                <c:forEach var="regionOption" items="${regionOptions}">
                                    <option value="${fn:escapeXml(regionOption)}"
                                            <c:if test="${region eq regionOption}">selected</c:if>>
                                        <c:out value="${regionOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                </fieldset>

                <fieldset class="form-section">
                    <legend>Budget &amp; Funding</legend>

                    <div class="grid four-col">
                        <div class="row">
                            <label for="estimatedBudget">Estimated budget</label>
                            <input id="estimatedBudget" name="estimatedBudget" type="number" min="0" step="0.01" required
                                   value="${fn:escapeXml(estimatedBudget)}" />
                        </div>
                        <div class="row">
                            <label for="currency">Currency</label>
                            <select id="currency" name="currency" required>
                                <option value="" <c:if test="${empty currency}">selected</c:if>>Select currency</option>
                                <c:forEach var="currencyOption" items="${currencyOptions}">
                                    <option value="${fn:escapeXml(currencyOption)}"
                                            <c:if test="${currency eq currencyOption}">selected</c:if>>
                                        <c:out value="${currencyOption}" />
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="row">
                            <label for="minContribution">Min contribution</label>
                            <input id="minContribution" name="minContribution" type="number" min="0" step="0.01"
                                   value="${fn:escapeXml(minContribution)}" />
                        </div>
                        <div class="row">
                            <label for="maxContribution">Max contribution</label>
                            <input id="maxContribution" name="maxContribution" type="number" min="0" step="0.01"
                                   value="${fn:escapeXml(maxContribution)}" />
                        </div>
                    </div>

                    <div class="grid four-col">
                        <div class="row">
                            <label for="targetDate">Target date</label>
                            <input id="targetDate" name="targetDate" type="date" required
                                   value="${fn:escapeXml(targetDate)}" />
                        </div>
                        <div class="row">
                            <label for="fundingModel">Funding model</label>
                            <select id="fundingModel" name="fundingModel" required>
                                <option value="" <c:if test="${empty fundingModel}">selected</c:if>>Select</option>
                                <option value="FLEXIBLE" <c:if test="${fundingModel eq 'FLEXIBLE'}">selected</c:if>>Flexible</option>
                                <option value="ALL_OR_NOTHING" <c:if test="${fundingModel eq 'ALL_OR_NOTHING'}">selected</c:if>>All or nothing</option>
                            </select>
                        </div>
                        <div class="row">
                            <label for="visibility">Visibility</label>
                            <select id="visibility" name="visibility" required>
                                <option value="" <c:if test="${empty visibility}">selected</c:if>>Select</option>
                                <option value="PUBLIC" <c:if test="${visibility eq 'PUBLIC'}">selected</c:if>>Public</option>
                                <option value="PRIVATE" <c:if test="${visibility eq 'PRIVATE'}">selected</c:if>>Private</option>
                                <option value="INVITE_ONLY" <c:if test="${visibility eq 'INVITE_ONLY'}">selected</c:if>>Invite only</option>
                            </select>
                        </div>
                        <div class="row">
                            <label for="contactPreference">Contact preference</label>
                            <select id="contactPreference" name="contactPreference" required>
                                <option value="" <c:if test="${empty contactPreference}">selected</c:if>>Select</option>
                                <option value="IN_APP_ONLY" <c:if test="${contactPreference eq 'IN_APP_ONLY'}">selected</c:if>>In-app only</option>
                                <option value="EMAIL_AFTER_AGREEMENT" <c:if test="${contactPreference eq 'EMAIL_AFTER_AGREEMENT'}">selected</c:if>>Email after agreement</option>
                                <option value="PHONE_AFTER_AGREEMENT" <c:if test="${contactPreference eq 'PHONE_AFTER_AGREEMENT'}">selected</c:if>>Phone after agreement</option>
                            </select>
                        </div>
                    </div>
                </fieldset>

                <fieldset class="form-section">
                    <legend>Visibility &amp; Links</legend>

                    <div class="grid three-col">
                        <div class="row">
                            <label for="websiteUrl">Website URL</label>
                            <input id="websiteUrl" name="websiteUrl" type="url" maxlength="255"
                                   value="${fn:escapeXml(websiteUrl)}" />
                        </div>
                        <div class="row">
                            <label for="repoUrl">Repository URL</label>
                            <input id="repoUrl" name="repoUrl" type="url" maxlength="255"
                                   value="${fn:escapeXml(repoUrl)}" />
                        </div>
                        <div class="row">
                            <label for="tags">Tags / keywords</label>
                            <input id="tags" name="tags" type="text" maxlength="500"
                                   value="${fn:escapeXml(tags)}"
                                   placeholder="innovation, ai, community" />
                        </div>
                    </div>
                </fieldset>

                <div class="actions">
                    <button type="submit">Save changes</button>
                </div>
            </form>
        </section>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
</body>
</html>
