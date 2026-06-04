<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>My Profile</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/project-dashboard.css" />
    
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/profile.css" />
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
          <c:when test="${profile.role eq 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/users" class="nav-link">Users</a>
            <a href="${pageContext.request.contextPath}/admin/sponsorships" class="nav-link">Sponsored Projects</a>
            <a href="${pageContext.request.contextPath}/admin/projects" class="nav-link">All Projects</a>
            <a href="${pageContext.request.contextPath}/admin/reclamations" class="nav-link">Complaints</a>
            <a href="${pageContext.request.contextPath}/profile" class="nav-link active">Profile</a>
           
                </c:when>
                <c:when test="${profile.role eq 'SPONSOR'}">
                    <a href="${pageContext.request.contextPath}/sponsor/dashboard" class="nav-link">Sponsor Dashboard</a>
                    <a href="${pageContext.request.contextPath}/sponsor/mine" class="nav-link">My Sponsored Projects</a>
                    <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                    <a href="${pageContext.request.contextPath}/profile" class="nav-link active">Profile</a>
                      
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/project/dashboard" class="nav-link">All Projects</a>
                    <a href="${pageContext.request.contextPath}/project/mine" class="nav-link">My Projects</a>
                    <a href="${pageContext.request.contextPath}/owner/requests" class="nav-link">My Requests</a>
                    <a href="${pageContext.request.contextPath}/project/create" class="nav-link">Create Project</a>
                      <a href="${pageContext.request.contextPath}/reclamation" class="nav-link">Complaints</a>
                       <a href="${pageContext.request.contextPath}/profile" class="nav-link active">Profile</a>
                </c:otherwise>
            </c:choose>
           
            
        </nav>
    </aside>
    <section class="dashboard-container">
<div class="profile-container${editMode eq true ? ' edit-mode' : ''}">
    <c:set var="defaultAvatarPath" value="/static/img/profile/default-avatar.png" />

    <%-- ── Page header ── --%>
        <div class="page-header">
        <h1>My Profile</h1>
    </div>

    <c:set var="isEditMode" value="${editMode eq true}" />

    <c:if test="${param.updated eq '1'}">
        <p class="success">Profile updated successfully.</p>
    </c:if>

    <c:if test="${not empty errors}">
        <div class="error">
            <p>Please fix the following:</p>
            <ul>
                <c:forEach var="error" items="${errors}">
                    <li><c:out value="${error}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/profile"
          enctype="multipart/form-data" autocomplete="off">
        <input type="hidden" name="csrfToken" value="${csrfToken}" />
        <input type="hidden" name="editMode" value="1" />

        <%-- ── Profile header with avatar ── --%>
        <div class="profile-header">
            <div class="avatar-wrapper">
                <c:choose>
                    <c:when test="${not empty profile.photoPath and fn:startsWith(profile.photoPath, '/')}">
                        <img class="avatar" src="${pageContext.request.contextPath}${fn:escapeXml(profile.photoPath)}" alt="Profile photo"
                             onerror="this.src='${pageContext.request.contextPath}${defaultAvatarPath}'" />
                    </c:when>
                    <c:when test="${not empty profile.photoPath}">
                        <img class="avatar" src="${fn:escapeXml(profile.photoPath)}" alt="Profile photo"
                             onerror="this.src='${pageContext.request.contextPath}${defaultAvatarPath}'" />
                    </c:when>
                    <c:otherwise>
                        <img class="avatar"
                             src="${pageContext.request.contextPath}${defaultAvatarPath}"
                             alt="Profile photo" />
                    </c:otherwise>
                </c:choose>
                <c:if test="${isEditMode}">
                    <label for="photoFile" class="avatar-edit-badge" aria-label="Edit photo">✎</label>
                </c:if>
            </div>
            <div class="header-text">
                <p class="name"><c:out value="${profile.firstName}"/> <c:out value="${profile.lastName}"/></p>
                <p class="meta"><c:out value="${profile.role}"/> · <c:out value="${profile.status}"/></p>
            </div>
        </div>

        <%-- ── Editable fields ── --%>
        <div class="form-grid">

            <%-- Username — unique identifier note --%>
            <div class="row">
                <div class="label-with-note">
                    <label for="username">Username</label>
                    <span class="field-note">must be unique</span>
                </div>
                <input id="username" name="username" type="text" maxlength="50" required
                       value="${fn:escapeXml(profile.username)}"
                       <c:if test="${not isEditMode}">readonly="readonly" class="readonly"</c:if> />
            </div>

            <div class="row">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" maxlength="120" required
                       value="${fn:escapeXml(profile.email)}"
                       <c:if test="${not isEditMode}">readonly="readonly" class="readonly"</c:if> />
            </div>

            <div class="row">
                <label for="firstName">First name</label>
                <input id="firstName" class="readonly" type="text" readonly
                       value="${fn:escapeXml(profile.firstName)}" />
            </div>

            <div class="row">
                <label for="lastName">Last name</label>
                <input id="lastName" class="readonly" type="text" readonly
                       value="${fn:escapeXml(profile.lastName)}" />
            </div>

            <div class="row">
                <label for="phoneNumber">Phone number</label>
                <input id="phoneNumber" name="phoneNumber" type="tel" maxlength="20"
                       inputmode="numeric" minlength="7" pattern="[0-9]{7,20}" title="Digits only, 7 to 20 characters."
                       value="${fn:escapeXml(profile.phoneNumber)}"
                       <c:if test="${not isEditMode}">readonly="readonly" class="readonly"</c:if> />
                <c:if test="${isEditMode}">
                    <div class="hint">Digits only, 7–20 characters.</div>
                </c:if>
            </div>

            <div class="row">
                <label for="address">Address</label>
                <input id="address" name="address" type="text" maxlength="255"
                       value="${fn:escapeXml(profile.address)}"
                       <c:if test="${not isEditMode}">readonly="readonly" class="readonly"</c:if> />
            </div>

            <div class="row">
                <label for="role">Role</label>
                <input id="role" class="readonly" type="text" readonly
                       value="${fn:escapeXml(profile.role)}" />
            </div>

            <div class="row">
                <label for="status">Status</label>
                <input id="status" class="readonly" type="text" readonly
                       value="${fn:escapeXml(profile.status)}" />
            </div>
            
            
            
            <div class="row">
    <label for="preferredCurrency">Devise préférée d'affichage</label>
    <c:choose>
        <c:when test="${isEditMode}">
            <select id="preferredCurrency" name="preferredCurrency">
                <option value="AUTO" 
                    ${empty profile.preferredCurrency or profile.preferredCurrency eq 'AUTO' 
                      ? 'selected' : ''}>
                    AUTO — devise du projet
                </option>
                <option value="DZD" 
                    ${profile.preferredCurrency eq 'DZD' ? 'selected' : ''}>
                    DZD — Dinar algérien
                </option>
                <option value="USD" 
                    ${profile.preferredCurrency eq 'USD' ? 'selected' : ''}>
                    USD — Dollar américain
                </option>
                <option value="EUR" 
                    ${profile.preferredCurrency eq 'EUR' ? 'selected' : ''}>
                    EUR — Euro
                </option>
                <option value="GBP" 
                    ${profile.preferredCurrency eq 'GBP' ? 'selected' : ''}>
                    GBP — Livre sterling
                </option>
            </select>
            <div class="hint">
                AUTO = affiche la devise originale du projet. 
                Autre = convertit automatiquement tous les montants.
            </div>
        </c:when>
        <c:otherwise>
            <input type="text" readonly class="readonly"
                   value="${empty profile.preferredCurrency 
                           ? 'AUTO' : profile.preferredCurrency}" />
        </c:otherwise>
    </c:choose>
</div>







            
            
            
            
            
            
        </div>

        <%-- Profile photo upload --%>
        <div class="row">
            <label for="photoFile">Profile photo</label>
            <c:choose>
                <c:when test="${isEditMode}">
                    <input id="photoFile" name="photoFile" type="file" class="photo-file-input" accept=".jpg,.jpeg,.png,.gif,.webp,image/*" />
                    <label for="photoFile" class="button secondary file-select-button">Edit photo</label>
                    <div class="hint">Choose an image from your computer to upload it to the server.</div>
                </c:when>
                <c:otherwise>
                    <div class="hint">Use “Edit profile” to upload a new photo.</div>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="row">
            <label for="bio">Bio</label>
            <textarea id="bio" name="bio" rows="5" maxlength="2000"
                      <c:if test="${not isEditMode}">readonly="readonly" class="readonly"</c:if>
            ><c:out value="${profile.bio}"/></textarea>
        </div>

        <%-- ── Change password — shown only in edit mode ── --%>
        <c:if test="${isEditMode}">
            <hr class="section-divider" />
            <p class="section-label">Change password <span class="hint" style="font-weight:400;">(leave blank to keep current password)</span></p>

            <div class="form-grid">
                <div class="row">
                    <label for="oldPassword">Current password</label>
                    <input id="oldPassword" name="oldPassword" type="password" maxlength="128" />
                </div>

                <div class="row">
                    <%-- spacer --%>
                </div>

                <div class="row">
                    <label for="newPassword">New password</label>
                    <input id="newPassword" name="newPassword" type="password" maxlength="128" />
                    <div class="hint">Min 10 chars with uppercase, lowercase, digit, and symbol.</div>
                </div>

                <div class="row">
                    <label for="confirmNewPassword">Confirm new password</label>
                    <input id="confirmNewPassword" name="confirmNewPassword" type="password" maxlength="128" />
                </div>
            </div>
        </c:if>

        <%-- ── Actions ── --%>
        <div class="actions">
            <c:choose>
                <c:when test="${isEditMode}">
                    <button type="submit">Save profile</button>
                    <a class="button secondary" href="${pageContext.request.contextPath}/profile">Cancel</a>
                </c:when>
                <c:otherwise>
                    <a class="button" href="${pageContext.request.contextPath}/profile?edit=1">Edit profile</a>
                </c:otherwise>
            </c:choose>
        </div>
    </form>
</div>
    </section>
</main>

<script src="${pageContext.request.contextPath}/static/js/sidebar.js"></script>
<script src="${pageContext.request.contextPath}/static/js/profile-form.js"></script>
</body>
</html>
