<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Register</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/auth.css" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>

<main class="auth-container">
    <section class="auth-card">
        <nav class="auth-tabs" aria-label="Authentication options">
            <a class="auth-tab" href="${pageContext.request.contextPath}/login">Login</a>
            <a class="auth-tab active" href="${pageContext.request.contextPath}/register" aria-current="page">Sign up</a>
        </nav>

        <h1>Sign up</h1>
        <p class="subtitle">Create your account to start your crowdfunding journey.</p>

        <c:if test="${not empty errors}">
            <div class="error">
                <ul>
                    <c:forEach var="error" items="${errors}">
                        <li><c:out value="${error}"/></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register" autocomplete="off">
            <input type="hidden" name="csrfToken" value="${csrfToken}" />

            <div class="row">
                <label for="fullName">Full name</label>
                <input id="fullName" name="fullName" type="text" maxlength="161" required value="${fn:escapeXml(fullName)}" />
            </div>

            <div class="row">
                <label for="username">Username</label>
                <input id="username" name="username" type="text" maxlength="50" required value="${fn:escapeXml(username)}" />
            </div>

            <div class="row">
                <label for="email">Email</label>
                <input id="email" name="email" type="email" maxlength="120" required value="${fn:escapeXml(email)}" />
            </div>

            <div class="row">
                <label for="role">Role</label>
                <select id="role" name="role" required>
                    <option value="" <c:if test="${empty role}">selected</c:if>>Select role</option>
                    <option value="OWNER" <c:if test="${role eq 'OWNER'}">selected</c:if>>Project owner</option>
                    <option value="SPONSOR" <c:if test="${role eq 'SPONSOR'}">selected</c:if>>Sponsor</option>
                </select>
            </div>

            <div class="row">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" maxlength="128" required aria-describedby="passwordRequirements" />
                <ul id="passwordRequirements" class="password-requirements">
                    <li data-rule="length">At least 10 characters</li>
                    <li data-rule="upper">At least one uppercase letter</li>
                    <li data-rule="lower">At least one lowercase letter</li>
                    <li data-rule="digit">At least one number</li>
                    <li data-rule="symbol">At least one symbol</li>
                </ul>
            </div>

            <div class="row">
                <label for="confirmPassword">Confirm password</label>
                <input id="confirmPassword" name="confirmPassword" type="password" maxlength="128" required />
            </div>

            <button type="submit">Sign up</button>
        </form>

        <p class="switch-link">Already registered? <a href="${pageContext.request.contextPath}/login">Login</a></p>
    </section>
</main>
<script src="${pageContext.request.contextPath}/static/js/register.js"></script>
</body>
</html>
