<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/auth.css" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/topbar.css" />
</head>
<body>
<%@ include file="header.jspf" %>
<main class="auth-container">
    <section class="auth-card">
        <nav class="auth-tabs" aria-label="Authentication options">
            <a class="auth-tab active" href="${pageContext.request.contextPath}/login" aria-current="page">Login</a>
            <a class="auth-tab" href="${pageContext.request.contextPath}/register">Sign up</a>
        </nav>

        <h1>Login</h1>
        <p class="subtitle">Welcome back, sign in to continue.</p>

        <c:if test="${param.registered eq '1'}">
            <p class="success">Registration completed. Please log in.</p>
        </c:if>

        <c:if test="${not empty errors}">
            <div class="error">
                <ul>
                    <c:forEach var="error" items="${errors}">
                        <li><c:out value="${error}"/></li>
                    </c:forEach>
                </ul>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
            <input type="hidden" name="csrfToken" value="${csrfToken}" />

            <div class="row">
                <label for="username">Username</label>
                <input id="username" name="username" type="text" maxlength="50" required value="${fn:escapeXml(username)}" />
            </div>

            <div class="row">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" maxlength="128" required />
            </div>

            <button type="submit">Login</button>
        </form>

        <p class="switch-link">No account yet? <a href="${pageContext.request.contextPath}/register">Sign up</a></p>
    </section>
</main>
</body>
</html>
